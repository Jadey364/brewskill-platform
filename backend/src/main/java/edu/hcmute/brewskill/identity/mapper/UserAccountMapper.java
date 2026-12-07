package edu.hcmute.brewskill.identity.mapper;

import edu.hcmute.brewskill.identity.dto.UserAccountView;
import edu.hcmute.brewskill.identity.entity.User;

public final class UserAccountMapper {
    private UserAccountMapper() {}

    public static UserAccountView account(User user) {
        return new UserAccountView(
                user.getId(),
                user.getFullName(),
                user.getUsername(),
                user.getEmail(),
                user.getRoles().stream().findFirst().orElse(null),
                user.getStatus(),
                user.getOnboardingStatus(),
                user.getCreatedAt(),
                user.getAuthorizationVersion(),
                IdentityMapper.signInMethods(user),
                user.getLastLoginAt());
    }
}
