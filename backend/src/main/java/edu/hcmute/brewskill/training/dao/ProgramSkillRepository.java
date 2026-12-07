package edu.hcmute.brewskill.training.dao;

import edu.hcmute.brewskill.training.entity.ProgramSkill;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProgramSkillRepository extends JpaRepository<ProgramSkill, Long> {
    List<ProgramSkill> findByProgram_IdAndRemovedAtIsNullOrderById(Long programId);

    java.util.List<edu.hcmute.brewskill.training.entity.ProgramSkill>
            findByProgram_IdInAndRemovedAtIsNullOrderById(java.util.Collection<Long> ids);
}
