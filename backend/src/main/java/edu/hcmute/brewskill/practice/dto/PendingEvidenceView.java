package edu.hcmute.brewskill.practice.dto;

import edu.hcmute.brewskill.competency.dto.CriterionView;
import java.time.Instant;
import java.util.List;

public record PendingEvidenceView(
        Long id,
        Long baristaId,
        String baristaName,
        Long skillId,
        String skillName,
        String fileUrl,
        String mediaUrl,
        String mediaType,
        String originalFilename,
        String notes,
        Instant submissionDate,
        List<CriterionView> criteria) {}
