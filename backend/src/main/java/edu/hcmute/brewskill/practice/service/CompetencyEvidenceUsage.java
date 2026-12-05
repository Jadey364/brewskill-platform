package edu.hcmute.brewskill.practice.service;

/** Internal read-only counts; no personal information or scores. */
public interface CompetencyEvidenceUsage {
    java.util.Map<Long, edu.hcmute.brewskill.practice.dto.EvidenceUsage> readUsage(
            java.util.Collection<Long> skillIds);
}
