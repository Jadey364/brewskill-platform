package edu.hcmute.brewskill.training.dto;

/** Immutable provider projection of distinct persisted participation associations. */
public record TrainingActivity(
        Long programId, Long programSkillId, Long enrollmentId, long activationVersion) {
    public TrainingActivity(Long programSkillId, Long enrollmentId, long activationVersion) {
        this(null, programSkillId, enrollmentId, activationVersion);
    }
}
