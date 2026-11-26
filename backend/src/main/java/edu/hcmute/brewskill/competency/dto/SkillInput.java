package edu.hcmute.brewskill.competency.dto;

import java.util.List;

public record SkillInput(
        String name, String scoringScale, List<CriterionInput> criteria, Long version) {}
