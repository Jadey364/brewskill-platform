package edu.hcmute.brewskill.practice.dao;

import edu.hcmute.brewskill.practice.entity.PracticeEvidence;
import edu.hcmute.brewskill.training.dto.TrainingActivity;
import java.util.*;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;

public interface TrainingEvidenceQueries extends Repository<PracticeEvidence, Long> {
    @Query(
            "select distinct new edu.hcmute.brewskill.training.dto.TrainingActivity(e.programSkillId,e.enrollmentId,e.activationVersion) from PracticeEvidence e where e.status in ('PENDING','ASSESSED') and e.programId=:programId and e.enrollmentId in :enrollments")
    List<TrainingActivity> submittedSkills(Long programId, Collection<Long> enrollments);
}
