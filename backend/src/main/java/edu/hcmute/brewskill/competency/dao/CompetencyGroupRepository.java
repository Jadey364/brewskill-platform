package edu.hcmute.brewskill.competency.dao;

import edu.hcmute.brewskill.competency.dto.GroupView;
import edu.hcmute.brewskill.competency.entity.CompetencyGroup;
import jakarta.persistence.LockModeType;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;

public interface CompetencyGroupRepository extends JpaRepository<CompetencyGroup, Long> {
    @Query(
            "select new edu.hcmute.brewskill.competency.dto.GroupView(g.id, g.name, g.description, g.version, count(s.id), g.status, g.createdAt, g.updatedAt) from CompetencyGroup g left join Skill s on s.group = g group by g.id, g.name, g.description, g.version, g.status, g.createdAt, g.updatedAt order by g.id")
    List<GroupView> listWithCounts();

    @Query(
            "select count(g) from CompetencyGroup g where lower(trim(g.name)) = lower(trim(:name)) and (:excluded is null or g.id <> :excluded)")
    long duplicateName(String name, Long excluded);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select g from CompetencyGroup g where g.id = :id")
    Optional<CompetencyGroup> lockById(@Param("id") Long id);
}
