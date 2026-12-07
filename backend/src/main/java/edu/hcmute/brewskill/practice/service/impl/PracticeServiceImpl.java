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
    private final edu.hcmute.brewskill.training.service.TrainingParticipationFacade training;
    @PersistenceContext private EntityManager entityManager;

    public PracticeServiceImpl(
            PracticeEvidenceRepository evidenceRepository,
            CurrentIdentityFacade identities,
            PracticeMediaStorage media,
            edu.hcmute.brewskill.training.service.TrainingParticipationFacade training) {
        this.evidenceRepository = evidenceRepository;
        this.identities = identities;
        this.media = media;
        this.training = training;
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

    private String notes(String value) {
        if (value == null) return null;
        if (value.length() > 2000)
            throw new PracticeFailure(
                    400, "VALIDATION_ERROR", "Notes must contain at most 2000 characters.");
        return value.strip().isEmpty() ? null : value.strip();
    }

    private PracticeEvidence create(
            long programId, long skillId, String value, MediaUpload file, String status) {
        Long baristaId = requireBarista();
        var participation =
                "DRAFT".equals(status)
                        ? training.resolveDraftScope(programId, skillId)
                        : training.requireSubmissionScope(programId, skillId);
        String checkedNotes = notes(value);
        if (file == null)
            throw new PracticeFailure(400, "MISSING_FILE", "Please select a file to upload.");
        String key = media.store(file);
        cleanup(key, null);
        String filename = key;
        PracticeEvidence evidence =
                new PracticeEvidence(
                        baristaId,
                        skillId,
                        checkedNotes,
                        status,
                        key,
                        normalizedType(file),
                        file.size(),
                        filename);
        evidence.assignParticipation(participation);
        return evidenceRepository.saveAndFlush(evidence);
    }

    private String normalizedType(MediaUpload file) {
        return file.contentType().split(";", 2)[0].strip().toLowerCase(java.util.Locale.ROOT);
    }

    @Override
    public PracticeEvidenceView submitEvidence(
            long programId, long skillId, String value, MediaUpload file) {
        return toView(create(programId, skillId, value, file, "PENDING"));
    }

    @Override
    public PracticeEvidenceView saveDraft(
            long programId, long skillId, String value, MediaUpload file) {
        return toView(create(programId, skillId, value, file, "DRAFT"));
    }

    private PracticeEvidence ownedDraft(long id) {
        Long owner = requireBarista();
        evidenceRepository
                .findById(id)
                .filter(e -> owner.equals(e.getBaristaId()) && "DRAFT".equals(e.getStatus()))
                .orElseThrow(() -> new PracticeFailure(404, "NOT_FOUND", "Draft was not found."));
        var row = lockedEvidence(id);
        if (!owner.equals(row.getBaristaId()) || !"DRAFT".equals(row.getStatus()))
            throw new PracticeFailure(404, "NOT_FOUND", "Draft was not found.");
        return row;
    }

    private PracticeEvidence lockedEvidence(Long id) {
        try {
            var row =
                    evidenceRepository
                            .lockForMutation(id)
                            .orElseThrow(
                                    () ->
                                            new PracticeFailure(
                                                    404, "NOT_FOUND", "Evidence was not found."));
            entityManager.refresh(row);
            return row;
        } catch (org.springframework.dao.PessimisticLockingFailureException conflict) {
            throw new PracticeFailure(
                    409,
                    "EVIDENCE_CONFLICT",
                    "Evidence is being changed. Reload before trying again.");
        }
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
        String checkedNotes = notes(value);
        String previous = evidence.getMediaKey();
        String key = file == null ? null : media.store(file);
        if (key != null) cleanup(key, previous);
        evidence.updateDraft(
                checkedNotes,
                key,
                key == null ? null : normalizedType(file),
                key == null ? null : file.size(),
                key == null ? null : key);
        evidenceRepository.saveAndFlush(evidence);
        return toView(evidence);
    }

    @Override
    public PracticeEvidenceView submitDraft(long id, long programId) {
        Long owner = requireBarista();
        var hint =
                evidenceRepository
                        .findById(id)
                        .filter(
                                e ->
                                        owner.equals(e.getBaristaId())
                                                && "DRAFT".equals(e.getStatus()))
                        .orElseThrow(
                                () ->
                                        new PracticeFailure(
                                                404, "NOT_FOUND", "Draft was not found."));
        var original = hint.participation();
        if (original != null && !original.programId().equals(programId))
            throw new PracticeFailure(
                    409, "EVIDENCE_CONFLICT", "The Draft belongs to a different training program.");
        var scope = training.requireSubmissionScope(programId, hint.getSkillId());
        var row = ownedDraft(id);
        var expected =
                new EvidenceParticipation(
                        scope.programId(),
                        scope.programSkillId(),
                        scope.enrollmentId(),
                        scope.enrollmentActivationVersion());
        if (!java.util.Objects.equals(original, row.participation())
                || original != null && !original.equals(expected))
            throw new PracticeFailure(
                    409,
                    "EVIDENCE_CONFLICT",
                    "The Draft assignment changed. Create a new Draft for the current training assignment.");
        if (original == null) row.assignParticipation(scope);
        row.submitDraft();
        evidenceRepository.saveAndFlush(row);
        return toView(row);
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
        if (reviewer && !owner && evidence.getProgramId() != null)
            training.requireProgressScope(evidence.getProgramId());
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
        List<PracticeEvidence> pending =
                evidenceRepository.scopedPendingEvidence(training.assessmentProgramIds());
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
        if (evidence.getProgramId() != null) training.requireProgressScope(evidence.getProgramId());
        return toPendingEvidenceView(evidence, loadCriteria(evidence.getSkillId()));
    }

    @Override
    @Transactional(propagation = org.springframework.transaction.annotation.Propagation.MANDATORY)
    public PendingEvidenceView requireAssessmentEvidence(Long id) {
        var actor = identities.requireCurrentIdentity();
        if (!actor.activeRoles().equals(java.util.Set.of(Role.TRAINER)))
            throw new PracticeFailure(403, "FORBIDDEN", "Access is denied.");
        var hint =
                evidenceRepository
                        .findById(id)
                        .orElseThrow(
                                () ->
                                        new PracticeFailure(
                                                404,
                                                "NOT_FOUND",
                                                "Evidence not found or already assessed."));
        var refs = hint.participation();
        if (refs != null)
            training.requireAssessmentScope(
                    refs.programId(),
                    refs.programSkillId(),
                    refs.enrollmentId(),
                    refs.activationVersion());
        PracticeEvidence row;
        try {
            row =
                    evidenceRepository
                            .lockForMutation(id)
                            .orElseThrow(
                                    () ->
                                            new PracticeFailure(
                                                    404,
                                                    "NOT_FOUND",
                                                    "Evidence not found or already assessed."));
        } catch (org.springframework.dao.PessimisticLockingFailureException conflict) {
            throw new PracticeFailure(
                    409,
                    "EVIDENCE_CONFLICT",
                    "Evidence is being assessed. Reload before trying again.");
        }

        entityManager.refresh(row);
        if (!"PENDING".equals(row.getStatus())
                || !java.util.Objects.equals(refs, row.participation()))
            throw new PracticeFailure(
                    409,
                    "EVIDENCE_CONFLICT",
                    "Evidence changed or has already been assessed. Reload before trying again.");
        return toPendingEvidenceView(row, loadCriteria(row.getSkillId()));
    }

    @Override
    public void markAsAssessed(Long id) {
        if (!identities
                .requireCurrentIdentity()
                .activeRoles()
                .equals(java.util.Set.of(Role.TRAINER)))
            throw new PracticeFailure(403, "FORBIDDEN", "Access is denied.");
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
                evidence.getUpdatedDate(),
                evidence.participation());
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
                criteria,
                evidence.participation());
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
