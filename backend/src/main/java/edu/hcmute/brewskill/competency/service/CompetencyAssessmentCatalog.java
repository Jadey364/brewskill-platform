package edu.hcmute.brewskill.competency.service;

import edu.hcmute.brewskill.competency.dto.SkillView;

public interface CompetencyAssessmentCatalog {
    /** Called by a trusted assessment writer inside its assessment transaction. */
    SkillView protectForAssessment(long skillId);
}
