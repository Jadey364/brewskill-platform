package edu.hcmute.brewskill.competency.mapper;

import edu.hcmute.brewskill.competency.dto.*;
import edu.hcmute.brewskill.competency.entity.*;
import org.springframework.stereotype.Component;

@Component
public class CompetencyMapper {
    public GroupView group(CompetencyGroup group, long count) {
        return new GroupView(
                group.getId(),
                group.getName(),
                group.getDescription(),
                group.getVersion(),
                count,
                group.getStatus(),
                group.getCreatedAt(),
                group.getUpdatedAt());
    }

    public SkillView skill(Skill skill) {
        return new SkillView(
                skill.getId(),
                skill.getGroupId(),
                skill.getName(),
                skill.getScoringScale(),
                skill.getVersion(),
                skill.isAssessmentProtected(),
                skill.getCriteria().stream()
                        .map(
                                c ->
                                        new CriterionView(
                                                c.getId(),
                                                c.getName(),
                                                c.getDescription(),
                                                c.getScoringGuide(),
                                                c.getPosition()))
                        .toList(),
                skill.getStatus(),
                skill.isEffectivelyActive(),
                skill.getCreatedAt(),
                skill.getUpdatedAt());
    }
}
