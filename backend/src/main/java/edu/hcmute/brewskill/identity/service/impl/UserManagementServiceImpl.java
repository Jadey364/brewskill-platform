package edu.hcmute.brewskill.identity.service.impl;

import edu.hcmute.brewskill.identity.dao.UserRepository;
import edu.hcmute.brewskill.identity.domain.*;
import edu.hcmute.brewskill.identity.dto.*;
import edu.hcmute.brewskill.identity.entity.User;
import edu.hcmute.brewskill.identity.mapper.UserAccountMapper;
import edu.hcmute.brewskill.identity.service.*;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.springframework.dao.PessimisticLockingFailureException;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class UserManagementServiceImpl implements UserManagementService {
    private final UserRepository users;
    private final CurrentIdentityFacade identities;
    private final edu.hcmute.brewskill.identity.dao.AdministrativeAuditLog audit;
    private final List<AccountRoleDependencies> dependencies;

    public UserManagementServiceImpl(
            UserRepository users,
            CurrentIdentityFacade identities,
            edu.hcmute.brewskill.identity.dao.AdministrativeAuditLog audit,
            List<AccountRoleDependencies> dependencies) {
        this.users = users;
        this.identities = identities;
        this.audit = audit;
        this.dependencies = List.copyOf(dependencies);
    }

    private CurrentIdentity adminIdentity() {
        CurrentIdentity identity = identities.requireCurrentIdentity();
        if (!identity.activeRoles().equals(Set.of(Role.ADMIN)))
            throw new UserManagementFailure(403, "FORBIDDEN", "Administrator access is required.");
        return identity;
    }

    private void validateAdmin(CurrentIdentity identity, User admin) {
        if (admin.getAuthorizationVersion() != identity.authenticatedVersion()
                || admin.getStatus() != AccountStatus.ACTIVE
                || admin.getOnboardingStatus() != OnboardingStatus.COMPLETED
                || !admin.getRoles().equals(Set.of(Role.ADMIN))
                || !admin.getDefaultActiveRoles().equals(Set.of(Role.ADMIN))) throw staleAdmin();
    }

    private void requireAdmin() {
        CurrentIdentity identity = adminIdentity();
        validateAdmin(identity, users.findById(identity.userId()).orElseThrow(this::staleAdmin));
    }

    private UserManagementFailure staleAdmin() {
        return new UserManagementFailure(
                401, "UNAUTHORIZED", "Your account has changed. Please sign in again.");
    }

    private UserManagementFailure invalid() {
        return new UserManagementFailure(
                400, "VALIDATION_ERROR", "The directory query is invalid.");
    }

    private <E extends Enum<E>> E filter(String raw, Class<E> type) {
        if (raw == null || raw.isBlank()) return null;
        try {
            return Enum.valueOf(type, raw);
        } catch (IllegalArgumentException error) {
            throw invalid();
        }
    }

    @Override
    public UserDirectory directory(
            int page, int size, String search, String role, String status, String sort) {
        requireAdmin();
        String query = search == null ? "" : search.strip();
        if (page < 0
                || size < 1
                || size > 100
                || (long) page * size > Integer.MAX_VALUE
                || query.length() > 254) throw invalid();
        String pattern =
                "%"
                        + query.toLowerCase(Locale.ROOT)
                                .replace("!", "!!")
                                .replace("%", "!%")
                                .replace("_", "!_")
                        + "%";
        var ids =
                users.findDirectoryIds(
                        pattern,
                        filter(role, Role.class),
                        filter(status, AccountStatus.class),
                        PageRequest.of(page, size, directorySort(sort)));
        Map<Long, User> accounts =
                ids.isEmpty()
                        ? Map.of()
                        : users.findDirectoryAccounts(ids.getContent()).stream()
                                .collect(Collectors.toMap(User::getId, Function.identity()));
        return new UserDirectory(
                ids.stream().map(accounts::get).map(UserAccountMapper::account).toList(),
                page,
                size,
                ids.getTotalElements(),
                ids.getTotalPages());
    }

    @Override
    @Transactional(
            readOnly = true,
            isolation = org.springframework.transaction.annotation.Isolation.REPEATABLE_READ)
    public AccountStatistics statistics() {
        requireAdmin();
        AccountStatistics counts = users.accountStatistics();
        Map<String, Long> byRole = new TreeMap<>();
        for (Role role : Role.values()) byRole.put(role.name(), 0L);
        byRole.put("UNASSIGNED", 0L);
        for (Object[] row : users.directoryRoleCounts())
            byRole.put(
                    row[0] == null ? "UNASSIGNED" : row[0].toString(),
                    ((Number) row[1]).longValue());
        return new AccountStatistics(
                counts.totalUsers(),
                counts.activeUsers(),
                counts.lockedUsers(),
                counts.inactiveUsers(),
                Map.copyOf(byRole));
    }

    private org.springframework.data.domain.Sort directorySort(String input) {
        String[] parts = (input == null ? "id:asc" : input).split(":", -1);
        if (parts.length != 2
                || !Set.of("id", "fullName", "username", "createdAt").contains(parts[0])
                || !Set.of("asc", "desc").contains(parts[1])) throw invalid();
        var sort =
                org.springframework.data.domain.Sort.by(
                        "asc".equals(parts[1])
                                ? org.springframework.data.domain.Sort.Direction.ASC
                                : org.springframework.data.domain.Sort.Direction.DESC,
                        parts[0]);
        return "id".equals(parts[0])
                ? sort
                : sort.and(org.springframework.data.domain.Sort.by("id"));
    }

    private void validateId(Long id) {
        if (id == null || id <= 0)
            throw new UserManagementFailure(
                    400, "VALIDATION_ERROR", "A positive account ID is required.");
    }

    private UserManagementFailure missing() {
        return new UserManagementFailure(404, "USER_NOT_FOUND", "The user account was not found.");
    }

    @Override
    public UserAccountView details(Long id) {
        requireAdmin();
        validateId(id);
        return UserAccountMapper.account(users.findById(id).orElseThrow(this::missing));
    }

    @Override
    public AdministrativeAuditPage audit(
            int page,
            int size,
            String search,
            String action,
            Long actor,
            Long target,
            java.time.Instant from,
            java.time.Instant to) {
        requireAdmin();
        String query = search == null ? "" : search.strip();
        if (page < 0
                || size < 1
                || size > 100
                || (long) page * size > Integer.MAX_VALUE
                || query.length() > 254
                || (actor != null && actor <= 0)
                || (target != null && target <= 0)
                || (from != null && to != null && from.isAfter(to))
                || (action != null
                        && !action.isBlank()
                        && !Set.of(
                                        "LOCK",
                                        "UNLOCK",
                                        "DEACTIVATE",
                                        "REACTIVATE",
                                        "CHANGE_ROLE",
                                        "APPROVE_MANAGER",
                                        "REJECT_MANAGER")
                                .contains(action))) throw invalid();
        return audit.read(page, size, query, action, actor, target, from, to);
    }

    private User lockTarget(Long id, long version) {
        CurrentIdentity identity = adminIdentity();
        validateId(id);
        if (version < 0) throw invalid();
        try {
            for (Long accountId : new TreeSet<>(List.of(identity.userId(), id))) {
                if (users.lockManagedIdentity(accountId).isEmpty()) {
                    if (accountId.equals(identity.userId())) throw staleAdmin();
                    throw missing();
                }
            }
        } catch (PessimisticLockingFailureException conflict) {
            throw new UserManagementFailure(
                    409,
                    "ACCOUNT_CONFLICT",
                    "The account is being updated. Reload before trying again.");
        }
        validateAdmin(identity, users.findById(identity.userId()).orElseThrow(this::staleAdmin));
        User target = users.findById(id).orElseThrow(this::missing);
        if (id.equals(identity.userId()))
            throw new UserManagementFailure(
                    409,
                    "SELF_MODIFICATION_PROHIBITED",
                    "You cannot change your own account access.");
        if (target.getRoles().contains(Role.ADMIN))
            throw new UserManagementFailure(
                    403, "ADMIN_PROTECTED", "ADMIN accounts require controlled provisioning.");
        if (target.getAuthorizationVersion() != version) throw conflict();
        return target;
    }

    private UserManagementFailure conflict() {
        return new UserManagementFailure(
                409,
                "ACCOUNT_CONFLICT",
                "The account has changed or is not eligible. Reload before trying again.");
    }

    private String reason(String reason) {
        if (reason == null || reason.isBlank() || reason.length() > 500)
            throw new UserManagementFailure(
                    400, "VALIDATION_ERROR", "A reason of 1 to 500 characters is required.");
        return reason.strip();
    }

    private void record(User target, String action, String reason, String before, String after) {
        User actor = users.findById(adminIdentity().userId()).orElseThrow(this::staleAdmin);
        audit.append(
                actor.getId(),
                actor.getFullName(),
                target.getId(),
                target.getFullName(),
                action,
                reason,
                before,
                after);
    }

    @Override
    @Transactional
    public UserAccountView changeStatus(Long id, long version, String action, String inputReason) {
        String reason = reason(inputReason);
        User target = lockTarget(id, version);
        AccountStatus before = target.getStatus();
        AccountStatus after =
                switch (action) {
                    case "lock" -> {
                        if (before != AccountStatus.ACTIVE) throw conflict();
                        yield AccountStatus.LOCKED;
                    }
                    case "unlock" -> {
                        if (before != AccountStatus.LOCKED) throw conflict();
                        yield AccountStatus.ACTIVE;
                    }
                    case "deactivate" -> {
                        if (before == AccountStatus.INACTIVE) throw conflict();
                        yield AccountStatus.INACTIVE;
                    }
                    case "reactivate" -> {
                        if (before != AccountStatus.INACTIVE) throw conflict();
                        yield AccountStatus.ACTIVE;
                    }
                    default -> throw invalid();
                };
        target.changeStatus(after);
        users.saveAndFlush(target);
        record(target, action.toUpperCase(Locale.ROOT), reason, before.name(), after.name());
        return UserAccountMapper.account(target);
    }

    @Override
    @Transactional
    public UserAccountView changeRole(Long id, long version, Role role, String inputReason) {
        String reason = reason(inputReason);
        if (role == null || role == Role.ADMIN || role == Role.MANAGER)
            throw new UserManagementFailure(
                    409,
                    "ROLE_PROHIBITED",
                    "ADMIN is controlled provisioning; MANAGER requires the existing approval workflow.");
        User target = lockTarget(id, version);
        if (target.getStatus() != AccountStatus.ACTIVE
                || target.getOnboardingStatus() != OnboardingStatus.COMPLETED
                || target.getRoles().size() != 1
                || target.getRoles().contains(role)) throw conflict();
        if (dependencies.size() != 4
                || dependencies.stream().anyMatch(provider -> provider.hasReferences(id)))
            throw new UserManagementFailure(
                    409,
                    "ROLE_DEPENDENCIES",
                    "Business references prevent this role change. Historical records are preserved.");
        String before = target.getRoles().iterator().next().name();
        target.replaceRoles(Set.of(role));
        users.saveAndFlush(target);
        record(target, "CHANGE_ROLE", reason, before, role.name());
        return UserAccountMapper.account(target);
    }
}
