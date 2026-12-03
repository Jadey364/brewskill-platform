package edu.hcmute.brewskill.competency.dao;

import edu.hcmute.brewskill.competency.entity.Skill;
import jakarta.persistence.LockModeType;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;

public interface SkillRepository extends JpaRepository<Skill, Long> {
    @Query(
            value = "select id from competency_skills where id=:id for update nowait",
            nativeQuery = true)
    Optional<Long> lockTrainingSkillId(Long id);

    @Query(
            value =
                    """
            select s.id,s.group_id,g.name,s.name,s.version from competency_skills s
            join competency_groups g on g.id=s.group_id where s.id in :ids order by s.id
            """,
            nativeQuery = true)
    List<Object[]> trainingReferences(java.util.Collection<Long> ids);

    @Query(
            "select distinct s from Skill s left join fetch s.criteria where s.group.id = :groupId order by s.id")
    List<Skill> listWithCriteria(@Param("groupId") Long groupId);

    @Query("select count(s) from Skill s where s.group.id = :groupId")
    long countByGroupId(@Param("groupId") Long groupId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select s from Skill s where s.id = :id")
    Optional<Skill> lockById(@Param("id") Long id);

    @Query("select distinct s from Skill s left join fetch s.criteria order by s.id")
    List<Skill> listAllWithCriteria();
}
