package edu.hcmute.brewskill.identity.service.impl;

import edu.hcmute.brewskill.identity.dao.UserRepository;
import edu.hcmute.brewskill.identity.domain.*;
import edu.hcmute.brewskill.identity.dto.*;
import edu.hcmute.brewskill.identity.service.*;
import java.util.*;
import org.springframework.dao.PessimisticLockingFailureException;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.*;

@Service
public class TrainingIdentityCatalogImpl implements TrainingIdentityCatalog {
    private final UserRepository users;
    private final CurrentIdentityFacade identities;

    public TrainingIdentityCatalogImpl(UserRepository users, CurrentIdentityFacade identities) {
        this.users = users;
        this.identities = identities;
    }

    private AuthenticationFailure invalid() {
        return new AuthenticationFailure(
                400, "VALIDATION_ERROR", "The assignment query is invalid.");
    }

    private CurrentIdentity actor() {
        var actor = identities.requireCurrentIdentity();
        if (actor.activeRoles().size() != 1 || actor.activeRoles().contains(Role.ADMIN))
            throw new AuthenticationFailure(403, "FORBIDDEN", "Access is denied.");
        return actor;
    }

    private void validateActor(CurrentIdentity actor, Object[] row) {
        if (((Number) row[7]).longValue() != actor.authenticatedVersion()
                || !"ACTIVE".equals(row[3])
                || !"COMPLETED".equals(row[4])
                || row[5] == null
                || row[6] == null
                || !Objects.equals(row[5], row[6])
                || !actor.activeRoles().equals(Set.of(Role.valueOf((String) row[5]))))
            throw new AuthenticationFailure(
                    401, "UNAUTHORIZED", "Your account has changed. Please sign in again.");
    }

    private TrainingIdentityRef reference(Object[] row) {
        Role role = row[5] == null ? null : Role.valueOf((String) row[5]);
        boolean eligible =
                "ACTIVE".equals(row[3])
                        && "COMPLETED".equals(row[4])
                        && role != null
                        && Objects.equals(row[5], row[6]);
        return new TrainingIdentityRef(
                ((Number) row[0]).longValue(),
                (String) row[1],
                (String) row[2],
                role,
                eligible,
                (String) row[8]);
    }

    @Override
    @Transactional(readOnly = true, propagation = Propagation.MANDATORY)
    public Map<Long, TrainingIdentityRef> readReferences(Collection<Long> ids) {
        var actor = actor();
        return references(actor, orderedIds(actor, ids));
    }

    private SortedSet<Long> orderedIds(CurrentIdentity actor, Collection<Long> ids) {
        if (ids == null || ids.size() > 1002 || ids.stream().anyMatch(id -> id == null || id <= 0))
            throw invalid();
        var ordered = new TreeSet<>(ids);
        ordered.add(actor.userId());
        return ordered;
    }

    private Map<Long, TrainingIdentityRef> references(CurrentIdentity actor, Collection<Long> ids) {
        var result = new LinkedHashMap<Long, TrainingIdentityRef>();
        for (var row : users.trainingReferences(ids)) {
            if (((Number) row[0]).longValue() == actor.userId()) validateActor(actor, row);
            var ref = reference(row);
            result.put(ref.id(), ref);
        }
        if (!result.containsKey(actor.userId()))
            throw new AuthenticationFailure(401, "UNAUTHORIZED", "Authentication is required.");
        return Map.copyOf(result);
    }

    @Override
    @Transactional(readOnly = true, isolation = Isolation.REPEATABLE_READ)
    public List<TrainingIdentityRef> eligibleUsers(Role role, String search, int page, int size) {
        return eligiblePage(role, search, page, size).items();
    }

    @Override
    @Transactional(readOnly = true, isolation = Isolation.REPEATABLE_READ)
    public TrainingIdentityPage eligiblePage(Role role, String search, int page, int size) {
        var actor = actor();
        if (!actor.activeRoles().contains(Role.MANAGER)
                        && !actor.activeRoles().contains(Role.TRAINER)
                || role == Role.TRAINER && !actor.activeRoles().contains(Role.MANAGER))
            throw new AuthenticationFailure(403, "FORBIDDEN", "Access is denied.");
        String query = search == null ? "" : search.strip();
        if (role != Role.BARISTA && role != Role.TRAINER
                || page < 0
                || size < 1
                || size > 100
                || (long) page * size > Integer.MAX_VALUE
                || query.length() > 254) throw invalid();
        var rows = users.trainingReferences(List.of(actor.userId()));
        if (rows.isEmpty())
            throw new AuthenticationFailure(401, "UNAUTHORIZED", "Authentication is required.");
        validateActor(actor, rows.get(0));
        String pattern =
                "%"
                        + query.toLowerCase(Locale.ROOT)
                                .replace("!", "!!")
                                .replace("%", "!%")
                                .replace("_", "!_")
                        + "%";
        var ids = users.findTrainingCandidateIds(role, pattern, PageRequest.of(page, size));
        var items =
                ids.isEmpty()
                        ? List.<TrainingIdentityRef>of()
                        : users.trainingReferences(ids.getContent()).stream()
                                .map(this::reference)
                                .filter(ref -> ref.eligible() && ref.role() == role)
                                .toList();
        return new TrainingIdentityPage(
                items, page, size, ids.getTotalElements(), ids.getTotalPages());
    }

    @Override
    @Transactional(propagation = Propagation.MANDATORY)
    public Map<Long, TrainingIdentityRef> lockReferences(Collection<Long> ids) {
        var actor = actor();
        var ordered = orderedIds(actor, ids);
        try {
            for (long id : ordered)
                if (users.lockManagedIdentity(id).isEmpty()) {
                    if (id == actor.userId())
                        throw new AuthenticationFailure(
                                401, "UNAUTHORIZED", "Authentication is required.");
                    throw invalid();
                }
        } catch (PessimisticLockingFailureException conflict) {
            throw new AuthenticationFailure(
                    409,
                    "ASSIGNMENT_CONFLICT",
                    "An assignment account is being updated. Reload before trying again.");
        }
        return references(actor, ordered);
    }
}
