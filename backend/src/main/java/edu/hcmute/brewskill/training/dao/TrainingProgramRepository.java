package edu.hcmute.brewskill.training.dao;

import edu.hcmute.brewskill.training.dto.ProgramListRow;
import edu.hcmute.brewskill.training.entity.TrainingProgram;
import java.time.LocalDate;
import java.util.*;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.*;

public interface TrainingProgramRepository extends JpaRepository<TrainingProgram, Long> {
    @Query(
            "select p.id from TrainingProgram p where p.id in :ids and p.status<>'DRAFT' and exists (select e.id from ProgramEnrollment e where e.program=p and e.baristaId=:baristaId and e.removedAt is null)")
    List<Long> ownRequestedIds(Long baristaId, Collection<Long> ids);

    @Query(
            "select p.id from TrainingProgram p where p.status<>'DRAFT' and (:trainerId is null or p.assignedTrainerId=:trainerId) order by p.id")
    List<Long> assessmentProgramIds(Long trainerId);

    @Query(
            """
     select p.id from TrainingProgram p where (:trainerId is null or p.assignedTrainerId=:trainerId)
     and (:status is null or p.status=:status)
     and (:skillId is null or exists (select s.id from ProgramSkill s where s.program=p and s.removedAt is null and s.skillId=:skillId))
     and (:deadline is null or (:deadline='UNSCHEDULED' and p.targetDate is null)
      or (:deadline='OVERDUE' and p.targetDate < :today)
      or (:deadline='DUE_SOON' and p.targetDate between :today and :soon)
      or (:deadline='ON_SCHEDULE' and p.targetDate > :soon))
     and (lower(p.name) like :pattern escape '!' or lower(p.description) like :pattern escape '!')
     """)
    Page<Long> managementIds(
            Long trainerId,
            String pattern,
            String status,
            Long skillId,
            String deadline,
            LocalDate today,
            LocalDate soon,
            Pageable page);

    @Query(
            """
     select new edu.hcmute.brewskill.training.dto.ProgramStatistics(count(p),
     coalesce(sum(case when p.status='ACTIVE' then 1L else 0L end),0L),
     coalesce(sum(case when p.status='DRAFT' then 1L else 0L end),0L),
     coalesce(sum(case when p.targetDate < :today then 1L else 0L end),0L))
     from TrainingProgram p where (:trainerId is null or p.assignedTrainerId=:trainerId)
     """)
    edu.hcmute.brewskill.training.dto.ProgramStatistics statistics(Long trainerId, LocalDate today);

    @Query(
            """
     select e.baristaId,count(distinct p.id) from ProgramEnrollment e join e.program p
     where e.baristaId in :ids and e.removedAt is null and p.status='ACTIVE'
     and (:trainerId is null or p.assignedTrainerId=:trainerId) group by e.baristaId
     """)
    List<Object[]> activeProgramCounts(Collection<Long> ids, Long trainerId);

    @Query(
            """
            select p from TrainingProgram p where p.id=:id and (:trainerId is null or p.assignedTrainerId=:trainerId)
            """)
    Optional<TrainingProgram> managementDetail(Long id, Long trainerId);

    @Query(
            """
            select p.id from TrainingProgram p where p.status<>'DRAFT' and (:status is null or p.status=:status)
            and exists (select e.id from ProgramEnrollment e where e.program=p and e.baristaId=:baristaId and e.removedAt is null)
            and (lower(p.name) like :pattern escape '!' or lower(p.description) like :pattern escape '!') order by p.id
            """)
    Page<Long> assignedIds(Long baristaId, String pattern, String status, Pageable page);

    @Query(
            """
            select p from TrainingProgram p where p.id=:id and p.status<>'DRAFT'
            and exists (select e.id from ProgramEnrollment e where e.program=p and e.baristaId=:baristaId and e.removedAt is null)
            """)
    Optional<TrainingProgram> assignedDetail(Long id, Long baristaId);

    @Query(
            """
            select new edu.hcmute.brewskill.training.dto.ProgramListRow(p.id,p.name,p.description,p.targetDate,p.status,p.version,p.assignedTrainerId,
            (select count(s) from ProgramSkill s where s.program=p and s.removedAt is null),
            (select count(e) from ProgramEnrollment e where e.program=p and e.removedAt is null),p.startDate,p.actualCompletionDate,(select count(m) from TrainingMaterial m where m.programId=p.id))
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
