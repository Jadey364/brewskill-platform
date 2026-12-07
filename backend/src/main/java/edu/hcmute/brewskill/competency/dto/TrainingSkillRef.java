package edu.hcmute.brewskill.competency.dto;

public record TrainingSkillRef(
        Long id, Long groupId, String groupName, String name, long version, boolean available) {
    public TrainingSkillRef(Long id, Long groupId, String groupName, String name, long version) {
        this(id, groupId, groupName, name, version, true);
    }
}
