package edu.hcmute.brewskill.training.dao;

import edu.hcmute.brewskill.training.entity.TrainingMaterial;
import java.util.*;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TrainingMaterialRepository extends JpaRepository<TrainingMaterial, Long> {
    List<TrainingMaterial> findByProgramIdOrderById(Long programId);

    Optional<TrainingMaterial> findByIdAndProgramId(Long id, Long programId);

    boolean existsByProgramIdAndCategoryAndDocumentKeyIsNull(Long programId, String category);
}
