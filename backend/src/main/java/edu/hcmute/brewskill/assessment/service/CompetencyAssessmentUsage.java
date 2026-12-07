package edu.hcmute.brewskill.assessment.service;

/** Internal read-only counts; no personal information or scores. */
public interface CompetencyAssessmentUsage {
    java.util.Map<Long, Long> readUsage(java.util.Map<Long, java.util.List<Long>> criteriaBySkill);
}
