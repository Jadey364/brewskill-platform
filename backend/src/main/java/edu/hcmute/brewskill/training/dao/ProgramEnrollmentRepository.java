package edu.hcmute.brewskill.training.dao;

import edu.hcmute.brewskill.training.entity.ProgramEnrollment;
import java.util.*;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface ProgramEnrollmentRepository extends JpaRepository<ProgramEnrollment, Long> {
    List<ProgramEnrollment> findByProgram_IdAndRemovedAtIsNullOrderById(Long programId);

    Optional<ProgramEnrollment> findByProgram_IdAndBaristaIdAndRemovedAtIsNull(
            Long programId, Long baristaId);

    @Query(
            "select e from ProgramEnrollment e where e.baristaId=:baristaId and e.removedAt is null and e.program.id in :ids")
    List<ProgramEnrollment> ownAssignments(Long baristaId, Collection<Long> ids);
}
