package edu.hcmute.brewskill.recommendation.dto;

/**
 * Computed gap-based recommendation (no persistence). skillId is the stable client record key.
 * priority is a deterministic presentation heuristic (gap >= 20 HIGH, >= 10 MEDIUM, else LOW), not
 * an approved scoring policy.
 */
public record TrainingRecommendation(
        Long skillId,
        Long groupId,
        String skillName,
        String groupName,
        double currentScore,
        double targetScore,
        double gap,
        String priority,
        String reason,
        String suggestedAction) {}
