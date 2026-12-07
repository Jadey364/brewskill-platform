package edu.hcmute.brewskill.practice.service.impl;

import edu.hcmute.brewskill.practice.dao.TrainingEvidenceQueries;
import edu.hcmute.brewskill.training.dto.TrainingActivity;
import edu.hcmute.brewskill.training.service.TrainingEvidenceProgress;
import edu.hcmute.brewskill.training.service.TrainingParticipationFacade;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.*;

@Service
@Transactional(readOnly = true, propagation = Propagation.MANDATORY)
public class TrainingEvidenceProgressImpl implements TrainingEvidenceProgress {
    private final TrainingEvidenceQueries queries;
    private final TrainingParticipationFacade training;

    public TrainingEvidenceProgressImpl(
            TrainingEvidenceQueries queries, TrainingParticipationFacade training) {
        this.queries = queries;
        this.training = training;
    }

    public List<TrainingActivity> submittedSkills(Long programId) {
        var scope = training.requireProgressScope(programId);
        return scope.enrollmentIds().isEmpty()
                ? List.of()
                : queries.submittedSkills(programId, scope.enrollmentIds());
    }
}
