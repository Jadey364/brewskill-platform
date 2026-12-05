package edu.hcmute.brewskill.competency.dto;

import java.util.List;

public record SkillUsage(
        long skillId,
        long criteriaCount,
        long trainingPrograms,
        long activeTrainingPrograms,
        long evidenceCount,
        long pendingEvidence,
        long assessments,
        boolean assessmentProtected,
        List<String> archiveBlockers,
        List<String> deleteBlockers) {}
