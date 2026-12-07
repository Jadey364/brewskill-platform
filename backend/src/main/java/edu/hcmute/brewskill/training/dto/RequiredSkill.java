package edu.hcmute.brewskill.training.dto;

public record RequiredSkill(
        Long skillId, Long groupId, String groupName, String name, boolean available) {
    public RequiredSkill(Long skillId, Long groupId, String groupName, String name) {
        this(skillId, groupId, groupName, name, true);
    }
}
