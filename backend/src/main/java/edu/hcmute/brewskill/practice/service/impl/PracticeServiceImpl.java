package edu.hcmute.brewskill.practice.service.impl;

import edu.hcmute.brewskill.competency.dto.CriterionView;
import edu.hcmute.brewskill.identity.domain.Role;
import edu.hcmute.brewskill.identity.service.CurrentIdentityFacade;
import edu.hcmute.brewskill.practice.dao.PracticeEvidenceRepository;
import edu.hcmute.brewskill.practice.dto.*;
import edu.hcmute.brewskill.practice.entity.PracticeEvidence;
import edu.hcmute.brewskill.practice.media.PracticeMediaStorage;
import edu.hcmute.brewskill.practice.service.*;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

@Service
@Transactional
public class PracticeServiceImpl implements PracticeService {
    private final PracticeEvidenceRepository evidenceRepository;
    private final CurrentIdentityFacade identities;
    private final PracticeMediaStorage media;
    @PersistenceContext private EntityManager entityManager;

    public PracticeServiceImpl(
            PracticeEvidenceRepository evidenceRepository,
            CurrentIdentityFacade identities,
            PracticeMediaStorage media) {
        this.evidenceRepository = evidenceRepository;
        this.identities = identities;
        this.media = media;
    }

    private Long requireBarista() {
        var identity = identities.requireCurrentIdentity();
        if (!identity.activeRoles().contains(Role.BARISTA))
            throw new PracticeFailure(403, "FORBIDDEN", "Access is denied.");
        return identity.userId();
    }

    private void requireReviewer() {
        var roles = identities.requireCurrentIdentity().activeRoles();
        if (!roles.contains(Role.TRAINER) && !roles.contains(Role.MANAGER))
            throw new PracticeFailure(403, "FORBIDDEN", "Access is denied.");
    }

    private void requireSkill(long skillId) {
        if (skillId <= 0)
            throw new PracticeFailure(400, "VALIDATION_ERROR", "A positive skill ID is required.");
        Number count =
                (Number)
                        entityManager
                                .createNativeQuery(
                                        "SELECT count(*) FROM competency_skills WHERE id = :id")
                                .setParameter("id", skillId)
                                .getSingleResult();
        if (count.longValue() == 0)
            throw new PracticeFailure(404, "NOT_FOUND", "Skill was not found.");
    }

    private String notes(String value) {
        if (value == null) return null;
        if (value.length() > 2000)
            throw new PracticeFailure(
                    400, "VALIDATION_ERROR", "Notes must contain at most 2000 characters.");
        return value.strip().isEmpty() ? null : value.strip();
    }

    private PracticeEvidence create(long skillId, String value, MediaUpload file, String status) {
        Long baristaId = requireBarista();
        requireSkill(skillId);
        if (file == null)
            throw new PracticeFailure(400, "MISSING_FILE", "Please select a file to upload.");
        String key = media.store(file);
        String filename = key;
        PracticeEvidence evidence =
                new PracticeEvidence(
                        baristaId,
                        skillId,
                        notes(value),
                        status,
                        key,
                        normalizedType(file),
                        file.size(),
                        filename);
        cleanup(key, null);
        return evidenceRepository.saveAndFlush(evidence);
    }

    private String normalizedType(MediaUpload file) {
        return file.contentType().split(";", 2)[0].strip().toLowerCase(java.util.Locale.ROOT);
    }

    @Override
    public PracticeEvidenceView submitEvidence(long skillId, String value, MediaUpload file) {
        return toView(create(skillId, value, file, "PENDING"));
    }

    @Override
    public PracticeEvidenceView saveDraft(long skillId, String value, MediaUpload file) {
        return toView(create(skillId, value, file, "DRAFT"));
    }

    private PracticeEvidence ownedDraft(long id) {
        Long baristaId = requireBarista();
        PracticeEvidence evidence =
                evidenceRepository
                        .findById(id)
                        .filter(e -> e.getBaristaId().equals(baristaId))
                        .filter(e -> "DRAFT".equals(e.getStatus()))
                        .orElseThrow(
                                () ->
                                        new PracticeFailure(
                                                404, "NOT_FOUND", "Draft was not found."));
        return evidence;
    }

    @Override
    @Transactional(readOnly = true)
    public List<PracticeEvidenceView> listDrafts() {
        return evidenceRepository
                .findByBaristaIdAndStatusOrderByUpdatedDateDesc(requireBarista(), "DRAFT")
                .stream()
                .map(this::toView)
                .toList();
    }

    @Override
    public PracticeEvidenceView updateDraft(long id, String value, MediaUpload file) {
        PracticeEvidence evidence = ownedDraft(id);
        String previous = evidence.getMediaKey();
        String key = file == null ? null : media.store(file);
        evidence.updateDraft(
                notes(value),
                key,
                key == null ? null : normalizedType(file),
                key == null ? null : file.size(),
                key == null ? null : key);
        if (key != null) cleanup(key, previous);
        evidenceRepository.saveAndFlush(evidence);
        return toView(evidence);
    }

    @Override
    public PracticeEvidenceView submitDraft(long id) {
        PracticeEvidence evidence = ownedDraft(id);
        evidence.submitDraft();
        evidenceRepository.saveAndFlush(evidence);
        return toView(evidence);
    }

    @Override
    public void deleteDraft(long id) {
        PracticeEvidence evidence = ownedDraft(id);
        String key = evidence.getMediaKey();
        evidenceRepository.delete(evidence);
        evidenceRepository.flush();
        TransactionSynchronizationManager.registerSynchronization(
                new TransactionSynchronization() {
                    @Override
                    public void afterCompletion(int status) {
                        if (status == STATUS_COMMITTED) media.remove(key);
                    }
                });
    }

    @Override
    @Transactional(readOnly = true)
    public List<PracticeEvidenceView> listHistory() {
        return evidenceRepository
                .findByBaristaIdAndStatusInOrderBySubmissionDateDesc(
                        requireBarista(), List.of("PENDING", "ASSESSED"))
                .stream()
                .map(this::toView)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public EvidenceMedia media(long id) {
        var identity = identities.requireCurrentIdentity();
        PracticeEvidence evidence =
                evidenceRepository
                        .findById(id)
                        .orElseThrow(
                                () ->
                                        new PracticeFailure(
                                                404,
                                                "MEDIA_NOT_FOUND",
                                                "Media file could not be loaded. Please try again later or contact support."));
        boolean owner =
                identity.activeRoles().contains(Role.BARISTA)
                        && evidence.getBaristaId().equals(identity.userId());
        boolean reviewer =
                identity.activeRoles().contains(Role.TRAINER)
                        || identity.activeRoles().contains(Role.MANAGER);
        if (!owner && !reviewer) throw new PracticeFailure(403, "FORBIDDEN", "Access is denied.");
        if (evidence.getMediaKey() == null)
            throw new PracticeFailure(
                    404,
                    "MEDIA_NOT_FOUND",
                    "Media file could not be loaded. Please try again later or contact support.");
        return new EvidenceMedia(media.read(evidence.getMediaKey()), evidence.getMediaType());
    }

    @Override
    @Transactional(readOnly = true)
    public List<PendingEvidenceView> listPendingEvidence() {
        requireReviewer();
        List<PracticeEvidence> pending = evidenceRepository.findPendingEvidence();
        List<PendingEvidenceView> result = new ArrayList<>(pending.size());
        for (PracticeEvidence evidence : pending)
            result.add(toPendingEvidenceView(evidence, List.of()));
        return result;
    }

    @Override
    @Transactional(readOnly = true)
    public PendingEvidenceView getPendingEvidenceWithCriteria(Long id) {
        requireReviewer();
        PracticeEvidence evidence =
                evidenceRepository
                        .findById(id)
                        .filter(e -> "PENDING".equals(e.getStatus()))
                        .orElse(null);
        if (evidence == null) return null;
        return toPendingEvidenceView(evidence, loadCriteria(evidence.getSkillId()));
    }

    @Override
    public void markAsAssessed(Long id) {
        evidenceRepository
                .findById(id)
                .ifPresent(
                        evidence -> {
                            evidence.markAsAssessed();
                            evidenceRepository.save(evidence);
                        });
    }

    private void cleanup(String created, String previous) {
        TransactionSynchronizationManager.registerSynchronization(
                new TransactionSynchronization() {
                    @Override
                    public void afterCompletion(int status) {
                        if (status == STATUS_COMMITTED) media.remove(previous);
                        else media.remove(created);
                    }
                });
    }

    private String mediaUrl(PracticeEvidence evidence) {
        return evidence.getMediaKey() == null
                ? null
                : "/practice/evidence/" + evidence.getId() + "/media";
    }

    private PracticeEvidenceView toView(PracticeEvidence evidence) {
        return new PracticeEvidenceView(
                evidence.getId(),
                evidence.getBaristaId(),
                evidence.getSkillId(),
                findSkillName(evidence.getSkillId()),
                evidence.getFileUrl(),
                mediaUrl(evidence),
                evidence.getMediaType(),
                evidence.getOriginalFilename(),
                evidence.getNotes(),
                evidence.getStatus(),
                evidence.getSubmissionDate(),
                evidence.getUpdatedDate());
    }

    private PendingEvidenceView toPendingEvidenceView(
            PracticeEvidence evidence, List<CriterionView> criteria) {
        return new PendingEvidenceView(
                evidence.getId(),
                evidence.getBaristaId(),
                findBaristaName(evidence.getBaristaId()),
                evidence.getSkillId(),
                findSkillName(evidence.getSkillId()),
                evidence.getFileUrl(),
                mediaUrl(evidence),
                evidence.getMediaType(),
                evidence.getOriginalFilename(),
                evidence.getNotes(),
                evidence.getSubmissionDate(),
                criteria);
    }

    private String findBaristaName(Long baristaId) {
        List<?> results =
                entityManager
                        .createNativeQuery("SELECT full_name FROM users WHERE id = :id")
                        .setParameter("id", baristaId)
                        .getResultList();
        return results.isEmpty() ? null : (String) results.get(0);
    }

    private String findSkillName(Long skillId) {
        List<?> results =
                entityManager
                        .createNativeQuery("SELECT name FROM competency_skills WHERE id = :id")
                        .setParameter("id", skillId)
                        .getResultList();
        return results.isEmpty() ? null : (String) results.get(0);
    }

    private List<CriterionView> loadCriteria(Long skillId) {
        List<?> rows =
                entityManager
                        .createNativeQuery(
                                """
                SELECT id, name, description
                FROM competency_criteria
                WHERE skill_id = :skillId
                ORDER BY position ASC
                """)
                        .setParameter("skillId", skillId)
                        .getResultList();
        List<CriterionView> criteria = new ArrayList<>(rows.size());
        for (Object row : rows) {
            Object[] values = (Object[]) row;
            criteria.add(
                    new CriterionView(
                            ((Number) values[0]).longValue(),
                            (String) values[1],
                            (String) values[2]));
        }
        return criteria;
    }
}
