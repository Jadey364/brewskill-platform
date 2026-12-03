package edu.hcmute.brewskill.competency.dto;

public record TrainingSkillRef(
        Long id, Long groupId, String groupName, String name, long version) {}
