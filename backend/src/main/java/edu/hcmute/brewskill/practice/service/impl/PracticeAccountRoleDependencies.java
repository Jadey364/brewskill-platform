package edu.hcmute.brewskill.practice.service.impl;

import edu.hcmute.brewskill.identity.service.AccountRoleDependencies;
import edu.hcmute.brewskill.practice.dao.PracticeAccountRoleDependenciesQueries;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.*;

@Service
@Transactional(propagation = Propagation.MANDATORY, readOnly = true)
public class PracticeAccountRoleDependencies implements AccountRoleDependencies {
    private final PracticeAccountRoleDependenciesQueries queries;

    public PracticeAccountRoleDependencies(PracticeAccountRoleDependenciesQueries queries) {
        this.queries = queries;
    }

    public boolean hasReferences(Long userId) {
        return queries.hasReferences(userId);
    }
}
