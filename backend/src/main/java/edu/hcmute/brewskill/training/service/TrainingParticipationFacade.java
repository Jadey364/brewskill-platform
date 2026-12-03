package edu.hcmute.brewskill.training.service;

import edu.hcmute.brewskill.training.dto.*;

/** Trusted consumers must join the same transaction before persisting their own data. */
public interface TrainingParticipationFacade {
    TrainingPage<MyProgramSummary> getMyAssignedPrograms(String search, int page, int size);

    MyProgramView readMyProgram(Long programId);

    ParticipationScope requireSubmissionScope(Long programId, Long skillId);

    ParticipationScope requireAssessmentScope(
            Long programId, Long programSkillId, Long enrollmentId, long activationVersion);
}
