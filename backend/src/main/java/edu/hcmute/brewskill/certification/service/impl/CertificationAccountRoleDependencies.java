package edu.hcmute.brewskill.certification.service.impl;

import edu.hcmute.brewskill.certification.dao.CertificationAccountRoleDependenciesQueries;
import edu.hcmute.brewskill.identity.service.AccountRoleDependencies;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.*;

@Service
@Transactional(propagation = Propagation.MANDATORY, readOnly = true)
public class CertificationAccountRoleDependencies implements AccountRoleDependencies {
    private final CertificationAccountRoleDependenciesQueries queries;

    public CertificationAccountRoleDependencies(
            CertificationAccountRoleDependenciesQueries queries) {
        this.queries = queries;
    }

    public boolean hasReferences(Long userId) {
        return queries.hasReferences(userId);
    }
}
