package edu.hcmute.brewskill.competency.dto;

import edu.hcmute.brewskill.competency.domain.ScoringScale;
import java.util.List;

public record SkillView(
        Long id,
        Long groupId,
        String name,
        ScoringScale scoringScale,
        long version,
        boolean assessmentProtected,
        List<CriterionView> criteria) {}
