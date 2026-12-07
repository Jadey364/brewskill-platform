package edu.hcmute.brewskill.training.service;

/** Internal read-only counts; no personal information or scores. */
public interface CompetencyUsageCatalog {
    java.util.Map<Long, edu.hcmute.brewskill.training.dto.CompetencyUsage> readUsage(
            java.util.Collection<Long> skillIds);
}
