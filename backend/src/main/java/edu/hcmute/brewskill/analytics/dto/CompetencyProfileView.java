package edu.hcmute.brewskill.analytics.dto;

import java.time.Instant;
import java.util.List;

/**
 * Personal competency profile. hasData=false means no completed assessment matches the current
 * filters (UC-06 exception 4.1); overallScore is then null and all collections are empty.
 */
public record CompetencyProfileView(
        Long baristaId,
        String baristaName,
        boolean hasData,
        Double overallScore,
        double targetScore,
        long assessedSkillCount,
        long skillGapCount,
        long assessmentCount,
        Instant lastAssessedAt,
        List<GroupScore> groups,
        List<SkillScore> skills,
        List<SkillGap> gaps,
        List<ProgressPoint> history) {

    public CompetencyProfileView {
        groups = List.copyOf(groups);
        skills = List.copyOf(skills);
        gaps = List.copyOf(gaps);
        history = List.copyOf(history);
    }

    public record GroupScore(
            Long groupId, String groupName, double score, long assessedSkillCount) {}

    /** One radar axis: latest normalized score of an assessed skill versus the target. */
    public record SkillScore(
            Long skillId,
            Long groupId,
            String groupName,
            String skillName,
            double score,
            double target,
            boolean gap,
            Instant assessedAt) {}

    public record SkillGap(
            Long skillId,
            Long groupId,
            String groupName,
            String skillName,
            double score,
            double target,
            double gap) {}

    /**
     * Monthly progress: average normalized skill score of assessments completed in that UTC
     * calendar month (yyyy-MM). Distinct from the latest-selection current profile.
     */
    public record ProgressPoint(String period, double score, long assessmentCount) {}
}
