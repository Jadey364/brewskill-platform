package edu.hcmute.brewskill.competency.service;

import edu.hcmute.brewskill.competency.dto.TrainingSkillRef;
import java.util.Collection;
import java.util.List;

public interface TrainingSkillCatalog {
    /** Caller has established read-only training resource scope in the same snapshot. */
    List<TrainingSkillRef> readReferences(Collection<Long> skillIds);

    /** Caller must lock identities and training scope before resolving Skill references. */
    List<TrainingSkillRef> resolveAndLock(Collection<Long> skillIds);
}
