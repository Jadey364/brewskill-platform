package edu.hcmute.brewskill.assessment.service.impl;

import edu.hcmute.brewskill.assessment.dao.TrainingAssessmentQueries;
import edu.hcmute.brewskill.training.dto.TrainingActivity;
import edu.hcmute.brewskill.training.service.TrainingAssessmentProgress;
import edu.hcmute.brewskill.training.service.TrainingParticipationFacade;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.*;

@Service
@Transactional(readOnly = true, propagation = Propagation.MANDATORY)
public class TrainingAssessmentProgressImpl implements TrainingAssessmentProgress {
    private final TrainingAssessmentQueries queries;
    private final TrainingParticipationFacade training;

    public TrainingAssessmentProgressImpl(
            TrainingAssessmentQueries queries, TrainingParticipationFacade training) {
        this.queries = queries;
        this.training = training;
    }

    public List<TrainingActivity> assessedSkills(Long programId) {
        var scope = training.requireProgressScope(programId);
        return scope.enrollmentIds().isEmpty()
                ? List.of()
                : queries.assessedSkills(programId, scope.enrollmentIds());
    }

    public List<TrainingActivity> myAssessedSkills(java.util.Collection<Long> ids) {
        var scopes = training.requireMyProgressScopes(ids);
        return scopes.isEmpty()
                ? List.of()
                : queries.myAssessedSkills(
                        ids,
                        scopes.stream().flatMap(scope -> scope.enrollmentIds().stream()).toList());
    }
}
