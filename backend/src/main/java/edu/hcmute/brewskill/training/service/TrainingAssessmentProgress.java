package edu.hcmute.brewskill.training.service;

import edu.hcmute.brewskill.training.dto.TrainingActivity;
import java.util.List;

/** Implemented by the owning downstream module; no persistence crosses this boundary. */
public interface TrainingAssessmentProgress {
    List<TrainingActivity> assessedSkills(Long programId);

    List<TrainingActivity> myAssessedSkills(java.util.Collection<Long> programIds);
}
