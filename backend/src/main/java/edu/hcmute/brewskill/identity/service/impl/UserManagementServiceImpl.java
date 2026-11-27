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

    public UserManagementServiceImpl(UserRepository users, CurrentIdentityFacade identities) {
        this.users = users;
        this.identities = identities;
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
    public UserDirectory directory(int page, int size, String search, String role, String status) {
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
                        PageRequest.of(page, size));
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
    public AccountStatistics statistics() {
        requireAdmin();
        return users.accountStatistics();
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
    @Transactional
    public UserAccountView changeStatus(Long id, long version, boolean lock) {
        CurrentIdentity identity = adminIdentity();
        validateId(id);
        if (version < 0)
            throw new UserManagementFailure(
                    400, "VALIDATION_ERROR", "A nonnegative version is required.");
        // A shared ascending order also serializes Admin-versus-Admin operations.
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
                    "The account is being updated. Reload the account before trying again.");
        }
        validateAdmin(identity, users.findById(identity.userId()).orElseThrow(this::staleAdmin));
        User target = users.findById(id).orElseThrow(this::missing);
        if (lock && id.equals(identity.userId()))
            throw new UserManagementFailure(
                    409, "SELF_LOCK_PROHIBITED", "You cannot lock your own account.");
        AccountStatus expected = lock ? AccountStatus.ACTIVE : AccountStatus.LOCKED;
        if (target.getAuthorizationVersion() != version || target.getStatus() != expected)
            throw new UserManagementFailure(
                    409,
                    "ACCOUNT_CONFLICT",
                    "The account has changed or is not eligible for this action. Reload the account before trying again.");
        target.changeStatus(lock ? AccountStatus.LOCKED : AccountStatus.ACTIVE);
        users.saveAndFlush(target);
        return UserAccountMapper.account(target);
    }
}
