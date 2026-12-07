package edu.hcmute.brewskill.competency.service.impl;

import edu.hcmute.brewskill.competency.dao.SkillRepository;
import edu.hcmute.brewskill.competency.dto.TrainingSkillRef;
import edu.hcmute.brewskill.competency.service.*;
import edu.hcmute.brewskill.identity.domain.*;
import edu.hcmute.brewskill.identity.service.CurrentIdentityFacade;
import java.util.*;
import org.springframework.dao.PessimisticLockingFailureException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.*;

@Service
public class TrainingSkillCatalogImpl implements TrainingSkillCatalog {
    private final SkillRepository skills;
    private final CurrentIdentityFacade identities;

    public TrainingSkillCatalogImpl(SkillRepository skills, CurrentIdentityFacade identities) {
        this.skills = skills;
        this.identities = identities;
    }

    @Override
    @Transactional(readOnly = true, propagation = Propagation.MANDATORY)
    public List<TrainingSkillRef> readReferences(Collection<Long> ids) {
        requireReferences(ids, true);
        return references(ids);
    }

    private void requireReferences(Collection<Long> ids, boolean allowEmpty) {
        var actor = identities.requireCurrentIdentity();
        if (actor.status() != AccountStatus.ACTIVE
                || actor.onboardingStatus() != OnboardingStatus.COMPLETED
                || actor.activeRoles().size() != 1
                || actor.activeRoles().contains(Role.ADMIN))
            throw new CompetencyFailure(403, "FORBIDDEN", "Access is denied.");
        if (ids == null
                || !allowEmpty && ids.isEmpty()
                || ids.size() > 1000
                || ids.stream().anyMatch(id -> id == null || id <= 0)
                || new HashSet<>(ids).size() != ids.size())
            throw new CompetencyFailure(
                    400, "VALIDATION_ERROR", "Valid unique skill IDs are required.");
    }

    private List<TrainingSkillRef> references(Collection<Long> ids) {
        if (ids.isEmpty()) return List.of();
        return skills.trainingReferences(ids).stream()
                .map(
                        row ->
                                new TrainingSkillRef(
                                        ((Number) row[0]).longValue(),
                                        ((Number) row[1]).longValue(),
                                        (String) row[2],
                                        (String) row[3],
                                        ((Number) row[4]).longValue(),
                                        (Boolean) row[5]))
                .toList();
    }

    @Override
    @Transactional(propagation = Propagation.MANDATORY)
    public List<TrainingSkillRef> resolveAndLock(Collection<Long> ids) {
        requireReferences(ids, false);
        try {
            for (long id : new TreeSet<>(ids))
                if (skills.lockTrainingSkillId(id).isEmpty())
                    throw new CompetencyFailure(
                            400,
                            "VALIDATION_ERROR",
                            "A selected competency skill is no longer available.");
        } catch (PessimisticLockingFailureException conflict) {
            throw new CompetencyFailure(
                    409,
                    "ASSIGNMENT_CONFLICT",
                    "A competency skill is being updated. Reload before trying again.");
        }
        var resolved = references(ids);
        if (resolved.stream().anyMatch(ref -> !ref.available()))
            throw new CompetencyFailure(
                    400, "VALIDATION_ERROR", "A selected competency skill is no longer available.");
        return resolved;
    }
}
