package edu.hcmute.brewskill.assessment.service.impl;

import edu.hcmute.brewskill.assessment.dao.*;
import edu.hcmute.brewskill.assessment.dto.*;
import edu.hcmute.brewskill.assessment.entity.*;
import edu.hcmute.brewskill.assessment.service.*;
import edu.hcmute.brewskill.competency.dto.CriterionView;
import edu.hcmute.brewskill.competency.service.CompetencyAssessmentCatalog;
import edu.hcmute.brewskill.identity.domain.Role;
import edu.hcmute.brewskill.identity.service.CurrentIdentityFacade;
import edu.hcmute.brewskill.practice.dto.PendingEvidenceView;
import edu.hcmute.brewskill.practice.service.PracticeService;
import java.util.Set;
import java.util.stream.Collectors;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class AssessmentServiceImpl implements AssessmentService {
    private final AssessmentRepository assessments;
    private final CriterionScoreRepository criterionScores;
    private final PracticeService practice;
    private final CompetencyAssessmentCatalog competencyCatalog;
    private final JdbcTemplate jdbc;
    private final CurrentIdentityFacade identities;

    public AssessmentServiceImpl(
            AssessmentRepository assessments,
            CriterionScoreRepository criterionScores,
            PracticeService practice,
            CompetencyAssessmentCatalog competencyCatalog,
            JdbcTemplate jdbc,
            CurrentIdentityFacade identities) {
        this.assessments = assessments;
        this.criterionScores = criterionScores;
        this.practice = practice;
        this.competencyCatalog = competencyCatalog;
        this.jdbc = jdbc;
        this.identities = identities;
    }

    @Override
    public AssessmentView submitAssessment(AssessmentInput input) {
        var identity = identities.requireCurrentIdentity();
        if (!identity.activeRoles().contains(Role.TRAINER))
            throw new AssessmentFailure(403, "FORBIDDEN", "Access is denied.");
        Long trainerId = identity.userId();

        PendingEvidenceView evidence = practice.requireAssessmentEvidence(input.evidenceId());
        if (evidence == null)
            throw new AssessmentFailure(
                    404, "NOT_FOUND", "Evidence not found or already assessed.");

        // Lock the skill and validate that all criteria are scored
        var skillSnapshot = competencyCatalog.protectForAssessment(evidence.skillId());
        Set<Long> expectedIds =
                skillSnapshot.criteria().stream()
                        .map(CriterionView::id)
                        .collect(Collectors.toSet());
        Set<Long> submittedIds =
                input.criterionScores().stream()
                        .map(CriterionScoreInput::criterionId)
                        .collect(Collectors.toSet());

        if (!expectedIds.equals(submittedIds)) {
            throw new AssessmentFailure(
                    400, "MISSING_SCORES", "Please provide a score for all assessment criteria.");
        }

        Assessment assessment =
                new Assessment(
                        input.evidenceId(),
                        evidence.baristaId(),
                        trainerId,
                        input.totalScore(),
                        input.feedback());
        assessment.assignParticipation(evidence.participation());
        assessments.saveAndFlush(assessment);

        for (var cs : input.criterionScores()) {
            criterionScores.save(
                    new CriterionScore(assessment.getId(), cs.criterionId(), cs.scoreValue()));
        }

        practice.markAsAssessed(input.evidenceId());
        recalculateBaristaScore(evidence.baristaId());

        return new AssessmentView(
                assessment.getId(),
                assessment.getEvidenceId(),
                assessment.getBaristaId(),
                assessment.getTrainerId(),
                assessment.getTotalScore(),
                assessment.getFeedback(),
                assessment.getAssessmentDate());
    }

    private void recalculateBaristaScore(Long baristaId) {
        Double avgScore =
                jdbc.queryForObject(
                        "SELECT COALESCE(AVG(total_score), 0.0) FROM assessments WHERE barista_id = ?",
                        Double.class,
                        baristaId);
        jdbc.update(
                "INSERT INTO analytics (user_id, competency_score) VALUES (?, ?) ON CONFLICT (user_id) DO UPDATE SET competency_score = EXCLUDED.competency_score",
                baristaId,
                avgScore);
    }
}
