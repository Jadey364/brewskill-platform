package edu.hcmute.brewskill.identity.service.impl;

import edu.hcmute.brewskill.identity.dto.ManagerRequestView;
import edu.hcmute.brewskill.identity.entity.*;

final class ManagerRequestViews {
    private ManagerRequestViews() {}

    static ManagerRequestView of(ManagerRoleRequest r, User u) {
        return new ManagerRequestView(
                r.getId(),
                u.getId(),
                u.getFullName(),
                u.getUsername(),
                u.getEmail(),
                r.getStatus(),
                r.getCreatedAt(),
                r.getReviewedAt(),
                r.getReviewerId(),
                r.getReason());
    }
}
