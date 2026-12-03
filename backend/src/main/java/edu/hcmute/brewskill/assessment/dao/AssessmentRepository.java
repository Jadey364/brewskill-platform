package edu.hcmute.brewskill.assessment.dao;

import edu.hcmute.brewskill.assessment.entity.Assessment;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AssessmentRepository extends JpaRepository<Assessment, Long> {}
