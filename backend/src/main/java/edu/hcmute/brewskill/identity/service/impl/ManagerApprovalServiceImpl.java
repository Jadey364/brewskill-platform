package edu.hcmute.brewskill.identity.service.impl;

import edu.hcmute.brewskill.identity.dao.*;
import edu.hcmute.brewskill.identity.domain.*;
import edu.hcmute.brewskill.identity.dto.*;
import edu.hcmute.brewskill.identity.entity.*;
import edu.hcmute.brewskill.identity.service.*;
import java.time.Clock;
import java.util.List;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class ManagerApprovalServiceImpl implements ManagerApprovalService {
    private final UserRepository users;
    private final ManagerRequestRepository requests;
    private final CurrentIdentityFacade identities;
    private final Clock clock;
    private final AdministrativeAuditLog audit;

    public ManagerApprovalServiceImpl(
            UserRepository users,
            ManagerRequestRepository requests,
            CurrentIdentityFacade identities,
            Clock clock,
            AdministrativeAuditLog audit) {
        this.users = users;
        this.requests = requests;
        this.identities = identities;
        this.clock = clock;
        this.audit = audit;
    }

    private Long requireAdmin() {
        CurrentIdentity identity = identities.requireCurrentIdentity();
        if (!identity.activeRoles().contains(Role.ADMIN)) throw denied();
        users.lockIdentity(identity.userId()).orElseThrow(this::denied);
        User admin = users.findById(identity.userId()).orElseThrow(this::denied);
        if (admin.getAuthorizationVersion() != identity.authenticatedVersion()
                || admin.getOnboardingStatus() != OnboardingStatus.COMPLETED
                || !admin.getDefaultActiveRoles().equals(java.util.Set.of(Role.ADMIN))
                || admin.getStatus() != AccountStatus.ACTIVE
                || !admin.getRoles().equals(java.util.Set.of(Role.ADMIN))) throw denied();
        return admin.getId();
    }

    @Override
    public List<ManagerRequestView> pending(int page) {
        return pending(page, "");
    }

    @Override
    public List<ManagerRequestView> pending(int page, String search) {
        requireAdmin();
        if (page < 0 || page > Integer.MAX_VALUE / 50)
            throw new AuthenticationFailure(400, "VALIDATION_ERROR", "Page must be nonnegative.");
        return requests.searchPending(searchPattern(search), PageRequest.of(page, 50)).stream()
                .map(r -> ManagerRequestViews.of(r, users.findById(r.getUserId()).orElseThrow()))
                .toList();
    }

    @Override
    public List<ManagerRequestView> history(int page, String status) {
        return history(page, status, "");
    }

    @Override
    public List<ManagerRequestView> history(int page, String status, String search) {
        requireAdmin();
        if (page < 0
                || page > Integer.MAX_VALUE / 50
                || !java.util.Set.of("PROCESSED", "APPROVED", "REJECTED").contains(status))
            throw new AuthenticationFailure(
                    400, "VALIDATION_ERROR", "The request history query is invalid.");
        return requests
                .searchHistory(status, searchPattern(search), PageRequest.of(page, 50))
                .stream()
                .map(r -> ManagerRequestViews.of(r, users.findById(r.getUserId()).orElseThrow()))
                .toList();
    }

    private String searchPattern(String search) {
        if (search == null || search.length() > 254)
            throw new AuthenticationFailure(
                    400, "VALIDATION_ERROR", "Search must not exceed 254 characters.");
        return "%"
                + search.strip()
                        .toLowerCase(java.util.Locale.ROOT)
                        .replace("!", "!!")
                        .replace("%", "!%")
                        .replace("_", "!_")
                + "%";
    }

    @Override
    public ManagerRequestView review(Long id, boolean approved, String reason) {
        Long admin = requireAdmin();
        if (reason == null || reason.isBlank() || reason.length() > 500)
            throw new AuthenticationFailure(
                    400,
                    "VALIDATION_ERROR",
                    "A decision reason of 1 to 500 characters is required.");
        reason = reason.strip();
        Long userId =
                requests.findUserId(id)
                        .orElseThrow(
                                () ->
                                        new AuthenticationFailure(
                                                404,
                                                "REQUEST_NOT_FOUND",
                                                "The role request was not found."));
        users.lockIdentity(userId).orElseThrow(this::denied);
        User user = users.findById(userId).orElseThrow(this::denied);
        ManagerRoleRequest request = requests.findById(id).orElseThrow();
        if (!"PENDING".equals(request.getStatus())
                || user.getStatus() != AccountStatus.ACTIVE
                || user.getOnboardingStatus() != OnboardingStatus.PENDING_APPROVAL)
            throw new AuthenticationFailure(
                    409,
                    "REQUEST_CONFLICT",
                    "The request or account is no longer eligible for review.");
        user.reviewManager(approved);
        request.review(approved, admin, reason, clock.instant());
        users.saveAndFlush(user);
        requests.saveAndFlush(request);
        User actor = users.findById(admin).orElseThrow(this::denied);
        audit.append(
                admin,
                actor.getFullName(),
                userId,
                user.getFullName(),
                approved ? "APPROVE_MANAGER" : "REJECT_MANAGER",
                reason,
                "PENDING",
                request.getStatus());
        return ManagerRequestViews.of(request, user);
    }

    private AuthenticationFailure denied() {
        return new AuthenticationFailure(403, "FORBIDDEN", "Administrator access is required.");
    }
}
