package edu.hcmute.brewskill.training.dao;

import edu.hcmute.brewskill.training.dto.ProgramListRow;
import edu.hcmute.brewskill.training.entity.TrainingProgram;
import java.util.*;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.*;

public interface TrainingProgramRepository extends JpaRepository<TrainingProgram, Long> {
    @Query(
            """
            select p.id from TrainingProgram p where (:trainerId is null or p.assignedTrainerId=:trainerId)
            and (lower(p.name) like :pattern escape '!' or lower(p.description) like :pattern escape '!') order by p.id
            """)
    Page<Long> managementIds(Long trainerId, String pattern, Pageable page);

    @Query(
            """
            select p from TrainingProgram p where p.id=:id and (:trainerId is null or p.assignedTrainerId=:trainerId)
            """)
    Optional<TrainingProgram> managementDetail(Long id, Long trainerId);

    @Query(
            """
            select p.id from TrainingProgram p where p.status='ACTIVE'
            and exists (select e.id from ProgramEnrollment e where e.program=p and e.baristaId=:baristaId and e.removedAt is null)
            and (lower(p.name) like :pattern escape '!' or lower(p.description) like :pattern escape '!') order by p.id
            """)
    Page<Long> assignedIds(Long baristaId, String pattern, Pageable page);

    @Query(
            """
            select p from TrainingProgram p where p.id=:id and p.status='ACTIVE'
            and exists (select e.id from ProgramEnrollment e where e.program=p and e.baristaId=:baristaId and e.removedAt is null)
            """)
    Optional<TrainingProgram> assignedDetail(Long id, Long baristaId);

    @Query(
            """
            select new edu.hcmute.brewskill.training.dto.ProgramListRow(p.id,p.name,p.description,p.targetDate,p.status,p.version,p.assignedTrainerId,
            (select count(s) from ProgramSkill s where s.program=p and s.removedAt is null),
            (select count(e) from ProgramEnrollment e where e.program=p and e.removedAt is null))
            from TrainingProgram p where p.id in :ids order by p.id
            """)
    List<ProgramListRow> summaries(Collection<Long> ids);

    @Query(
            value = "select id,assigned_trainer_id,version from training_programs where id=:id",
            nativeQuery = true)
    List<Object[]> discover(Long id);

    @Query(
            value = "select id from training_programs where id=:id for update nowait",
            nativeQuery = true)
    Optional<Long> lockProgram(Long id);
}
