package edu.hcmute.brewskill.assessment.service.impl;

import edu.hcmute.brewskill.assessment.dao.AssessmentAccountRoleDependenciesQueries;
import edu.hcmute.brewskill.identity.service.AccountRoleDependencies;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.*;

@Service
@Transactional(propagation = Propagation.MANDATORY, readOnly = true)
public class AssessmentAccountRoleDependencies implements AccountRoleDependencies {
    private final AssessmentAccountRoleDependenciesQueries queries;

    public AssessmentAccountRoleDependencies(AssessmentAccountRoleDependenciesQueries queries) {
        this.queries = queries;
    }

    public boolean hasReferences(Long userId) {
        return queries.hasReferences(userId);
    }
}
