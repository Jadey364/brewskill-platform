package edu.hcmute.brewskill.competency.dto;

import java.util.List;

public record CompetencyWorkspace(
        List<GroupView> groups, List<SkillView> skills, List<SkillUsage> usage) {}
