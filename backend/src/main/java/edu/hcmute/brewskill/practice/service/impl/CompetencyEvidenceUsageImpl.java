package edu.hcmute.brewskill.practice.service.impl;

import edu.hcmute.brewskill.identity.domain.Role;
import edu.hcmute.brewskill.identity.service.CurrentIdentityFacade;
import edu.hcmute.brewskill.practice.dao.CompetencyEvidenceQueries;
import edu.hcmute.brewskill.practice.service.CompetencyEvidenceUsage;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class CompetencyEvidenceUsageImpl implements CompetencyEvidenceUsage {
    private final CompetencyEvidenceQueries queries;
    private final CurrentIdentityFacade identities;

    public CompetencyEvidenceUsageImpl(
            CompetencyEvidenceQueries queries, CurrentIdentityFacade identities) {
        this.queries = queries;
        this.identities = identities;
    }

    public java.util.Map<Long, edu.hcmute.brewskill.practice.dto.EvidenceUsage> readUsage(
            java.util.Collection<Long> skillIds) {
        var roles = identities.requireCurrentIdentity().activeRoles();
        if (!roles.contains(Role.TRAINER) && !roles.contains(Role.MANAGER))
            throw new org.springframework.security.access.AccessDeniedException(
                    "Access is denied.");
        var ids = skillIds;
        if (ids == null || ids.size() > 1000 || ids.stream().anyMatch(id -> id == null || id <= 0))
            throw new IllegalArgumentException("A bounded positive skill-ID batch is required.");
        if (ids.isEmpty()) return java.util.Map.of();
        return queries.read(skillIds);
    }
}
