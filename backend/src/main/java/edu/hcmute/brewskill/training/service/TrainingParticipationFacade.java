package edu.hcmute.brewskill.training.service;

import edu.hcmute.brewskill.training.dto.*;

/** Trusted consumers must join the same transaction before persisting their own data. */
public interface TrainingParticipationFacade {
    TrainingPage<MyProgramSummary> getMyAssignedPrograms(String search, int page, int size);

    TrainingPage<MyProgramSummary> getMyAssignedPrograms(
            String search, int page, int size, String status);

    MyProgramView readMyProgram(Long programId);

    TrainingProgressScope requireProgressScope(Long programId);

    java.util.List<Long> assessmentProgramIds();

    java.util.List<TrainingProgressScope> requireMyProgressScopes(
            java.util.Collection<Long> programIds);

    ParticipationScope resolveDraftScope(Long programId, Long skillId);

    ParticipationScope requireSubmissionScope(Long programId, Long skillId);

    ParticipationScope requireAssessmentScope(
            Long programId, Long programSkillId, Long enrollmentId, long activationVersion);
}
