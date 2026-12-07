package edu.hcmute.brewskill.training.dto;

import java.util.List;

public record ProgramProgress(
        Long programId,
        int totalBaristas,
        int completedBaristas,
        int inProgressBaristas,
        int notStartedBaristas,
        Double overallPercentage,
        boolean available,
        List<BaristaProgress> baristas) {
    public record SkillProgress(
            Long skillId, Long programSkillId, String name, String status, boolean assessed) {}

    public record BaristaProgress(
            Long userId,
            String fullName,
            int assessedSkills,
            int pendingSkills,
            int remainingSkills,
            Double percentage,
            List<SkillProgress> skills,
            String username) {
        public BaristaProgress(
                Long userId,
                String fullName,
                int assessedSkills,
                int pendingSkills,
                int remainingSkills,
                Double percentage,
                List<SkillProgress> skills) {
            this(
                    userId,
                    fullName,
                    assessedSkills,
                    pendingSkills,
                    remainingSkills,
                    percentage,
                    skills,
                    null);
        }
    }
}
