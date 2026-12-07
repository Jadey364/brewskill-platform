package edu.hcmute.brewskill.training.service;

import edu.hcmute.brewskill.identity.domain.Role;
import edu.hcmute.brewskill.training.dto.*;

/** Training management operations and transactional scope foundations. */
public interface TrainingProgramService {
    TrainingPage<ProgramSummary> list(String search, int page, int size);

    TrainingPage<ProgramSummary> list(String search, int page, int size, ProgramFilter filter);

    ProgramView transition(Long programId, ProgramCommands.Lifecycle input);

    ProgramView extendDeadline(Long programId, ProgramCommands.Deadline input);

    ProgramView get(Long programId);

    ProgramView create(ProgramInput input);

    ProgramView update(Long programId, ProgramInput input);

    TrainingPage<AssignmentOption> assignmentOptions(Role role, String search, int page, int size);

    Long validateNewAssignments(ProgramInput input);

    void requireManagementScope(Long programId, long expectedVersion);
}
