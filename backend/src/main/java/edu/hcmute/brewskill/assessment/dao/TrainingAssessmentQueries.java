package edu.hcmute.brewskill.assessment.dao;

import edu.hcmute.brewskill.assessment.entity.Assessment;
import edu.hcmute.brewskill.training.dto.TrainingActivity;
import java.util.*;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;

public interface TrainingAssessmentQueries extends Repository<Assessment, Long> {
    @Query(
            "select distinct new edu.hcmute.brewskill.training.dto.TrainingActivity(a.programSkillId,a.enrollmentId,a.activationVersion) from Assessment a where a.programId=:programId and a.enrollmentId in :enrollments")
    List<TrainingActivity> assessedSkills(Long programId, Collection<Long> enrollments);

    @Query(
            "select distinct new edu.hcmute.brewskill.training.dto.TrainingActivity(a.programId,a.programSkillId,a.enrollmentId,a.activationVersion) from Assessment a where a.programId in :programIds and a.enrollmentId in :enrollments")
    List<TrainingActivity> myAssessedSkills(
            Collection<Long> programIds, Collection<Long> enrollments);
}
