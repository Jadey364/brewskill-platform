package edu.hcmute.brewskill.practice.service.impl;

import edu.hcmute.brewskill.competency.dto.CriterionView;
import edu.hcmute.brewskill.identity.domain.Role;
import edu.hcmute.brewskill.identity.service.CurrentIdentityFacade;
import edu.hcmute.brewskill.practice.dao.PracticeEvidenceRepository;
import edu.hcmute.brewskill.practice.dto.*;
import edu.hcmute.brewskill.practice.entity.PracticeEvidence;
import edu.hcmute.brewskill.practice.service.*;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class PracticeServiceImpl implements PracticeService {

    private final PracticeEvidenceRepository evidenceRepository;
    private final CurrentIdentityFacade identities;

    @PersistenceContext private EntityManager entityManager;

    public PracticeServiceImpl(
            PracticeEvidenceRepository evidenceRepository, CurrentIdentityFacade identities) {
        this.evidenceRepository = evidenceRepository;
        this.identities = identities;
    }

    @Override
    public PracticeEvidenceView submitEvidence(PracticeEvidenceInput input) {
        var identity = identities.requireCurrentIdentity();

        if (!identity.activeRoles().contains(Role.BARISTA)) {
            throw new PracticeFailure(403, "FORBIDDEN", "Access is denied.");
        }

        Long baristaId = identity.userId();

        PracticeEvidence evidence =
                new PracticeEvidence(baristaId, input.skillId(), input.fileUrl(), input.notes());

        PracticeEvidence saved = evidenceRepository.save(evidence);

        return new PracticeEvidenceView(
                saved.getId(),
                saved.getBaristaId(),
                saved.getSkillId(),
                saved.getFileUrl(),
                saved.getNotes(),
                saved.getStatus(),
                saved.getSubmissionDate());
    }

    @Override
    @Transactional(readOnly = true)
    public List<PendingEvidenceView> listPendingEvidence() {
        var identity = identities.requireCurrentIdentity();

        if (!identity.activeRoles().contains(Role.TRAINER)
                && !identity.activeRoles().contains(Role.MANAGER)) {
            throw new PracticeFailure(403, "FORBIDDEN", "Access is denied.");
        }

        List<PracticeEvidence> pending = evidenceRepository.findPendingEvidence();

        List<PendingEvidenceView> result = new ArrayList<>(pending.size());

        for (PracticeEvidence evidence : pending) {
            result.add(toPendingEvidenceView(evidence, List.of()));
        }

        return result;
    }

    @Override
    @Transactional(readOnly = true)
    public PendingEvidenceView getPendingEvidenceWithCriteria(Long id) {
        var identity = identities.requireCurrentIdentity();

        if (!identity.activeRoles().contains(Role.TRAINER)
                && !identity.activeRoles().contains(Role.MANAGER)) {
            throw new PracticeFailure(403, "FORBIDDEN", "Access is denied.");
        }

        PracticeEvidence evidence =
                evidenceRepository
                        .findById(id)
                        .filter(e -> "PENDING".equals(e.getStatus()))
                        .orElse(null);

        if (evidence == null) {
            return null;
        }

        List<CriterionView> criteria = loadCriteria(evidence.getSkillId());

        return toPendingEvidenceView(evidence, criteria);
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

    private PendingEvidenceView toPendingEvidenceView(
            PracticeEvidence evidence, List<CriterionView> criteria) {

        String baristaName = findBaristaName(evidence.getBaristaId());
        String skillName = findSkillName(evidence.getSkillId());

        return new PendingEvidenceView(
                evidence.getId(),
                evidence.getBaristaId(),
                baristaName,
                evidence.getSkillId(),
                skillName,
                evidence.getFileUrl(),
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
