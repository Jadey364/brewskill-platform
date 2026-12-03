package edu.hcmute.brewskill.assessment.service;

import edu.hcmute.brewskill.assessment.dto.*;

public interface AssessmentService {
    AssessmentView submitAssessment(AssessmentInput input);
}
