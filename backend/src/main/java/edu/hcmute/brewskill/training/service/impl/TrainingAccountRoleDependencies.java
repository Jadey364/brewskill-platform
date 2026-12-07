package edu.hcmute.brewskill.training.service.impl;

import edu.hcmute.brewskill.identity.service.AccountRoleDependencies;
import edu.hcmute.brewskill.training.dao.TrainingAccountRoleDependenciesQueries;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.*;

@Service
@Transactional(propagation = Propagation.MANDATORY, readOnly = true)
public class TrainingAccountRoleDependencies implements AccountRoleDependencies {
    private final TrainingAccountRoleDependenciesQueries queries;

    public TrainingAccountRoleDependencies(TrainingAccountRoleDependenciesQueries queries) {
        this.queries = queries;
    }

    public boolean hasReferences(Long userId) {
        return queries.hasReferences(userId);
    }
}
