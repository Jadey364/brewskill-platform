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

    public ManagerApprovalServiceImpl(
            UserRepository users,
            ManagerRequestRepository requests,
            CurrentIdentityFacade identities,
            Clock clock) {
        this.users = users;
        this.requests = requests;
        this.identities = identities;
        this.clock = clock;
    }

    private Long requireAdmin() {
        CurrentIdentity identity = identities.requireCurrentIdentity();
        if (!identity.activeRoles().contains(Role.ADMIN)) throw denied();
        users.lockIdentity(identity.userId()).orElseThrow(this::denied);
        User admin = users.findById(identity.userId()).orElseThrow(this::denied);
        if (admin.getStatus() != AccountStatus.ACTIVE
                || !admin.getRoles().equals(java.util.Set.of(Role.ADMIN))) throw denied();
        return admin.getId();
    }

    @Override
    public List<ManagerRequestView> pending(int page) {
        requireAdmin();
        if (page < 0)
            throw new AuthenticationFailure(400, "VALIDATION_ERROR", "Page must be nonnegative.");
        return requests
                .findByStatusOrderByCreatedAtAscIdAsc("PENDING", PageRequest.of(page, 50))
                .stream()
                .map(r -> ManagerRequestViews.of(r, users.findById(r.getUserId()).orElseThrow()))
                .toList();
    }

    @Override
    public ManagerRequestView review(Long id, boolean approved, String reason) {
        Long admin = requireAdmin();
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
        return ManagerRequestViews.of(request, user);
    }

    private AuthenticationFailure denied() {
        return new AuthenticationFailure(403, "FORBIDDEN", "Administrator access is required.");
    }
}
