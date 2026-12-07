package edu.hcmute.brewskill.training.service;

import edu.hcmute.brewskill.training.dto.TrainingActivity;
import java.util.List;

/** Implemented by the owning downstream module; no persistence crosses this boundary. */
public interface TrainingEvidenceProgress {
    List<TrainingActivity> submittedSkills(Long programId);
}
