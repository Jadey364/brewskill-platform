package edu.hcmute.brewskill.assessment.service.impl;

import edu.hcmute.brewskill.assessment.dao.CompetencyAssessmentQueries;
import edu.hcmute.brewskill.assessment.service.CompetencyAssessmentUsage;
import edu.hcmute.brewskill.identity.domain.Role;
import edu.hcmute.brewskill.identity.service.CurrentIdentityFacade;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class CompetencyAssessmentUsageImpl implements CompetencyAssessmentUsage {
    private final CompetencyAssessmentQueries queries;
    private final CurrentIdentityFacade identities;

    public CompetencyAssessmentUsageImpl(
            CompetencyAssessmentQueries queries, CurrentIdentityFacade identities) {
        this.queries = queries;
        this.identities = identities;
    }

    public java.util.Map<Long, Long> readUsage(
            java.util.Map<Long, java.util.List<Long>> criteriaBySkill) {
        var roles = identities.requireCurrentIdentity().activeRoles();
        if (!roles.contains(Role.TRAINER) && !roles.contains(Role.MANAGER))
            throw new org.springframework.security.access.AccessDeniedException(
                    "Access is denied.");
        var ids = criteriaBySkill.keySet();
        if (ids == null || ids.size() > 1000 || ids.stream().anyMatch(id -> id == null || id <= 0))
            throw new IllegalArgumentException("A bounded positive skill-ID batch is required.");
        if (ids.isEmpty()) return java.util.Map.of();
        return queries.read(criteriaBySkill);
    }
}
