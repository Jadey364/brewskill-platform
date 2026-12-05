package edu.hcmute.brewskill.identity.mapper;

import edu.hcmute.brewskill.identity.domain.Role;
import edu.hcmute.brewskill.identity.dto.CurrentIdentity;
import edu.hcmute.brewskill.identity.entity.User;
import java.util.*;

public final class IdentityMapper {
    private IdentityMapper() {}

    public static CurrentIdentity current(User u, Set<Role> active) {
        Set<String> methods = new HashSet<>();
        if (u.hasLocalPassword()) methods.add("PASSWORD");
        if (u.hasGoogleIdentity()) methods.add("GOOGLE");
        return new CurrentIdentity(
                u.getId(),
                u.getUsername(),
                u.getFullName(),
                u.getRoles(),
                active,
                u.getStatus(),
                u.getDefaultActiveRoles(),
                u.getOnboardingStatus(),
                u.getEmail(),
                u.getCreatedAt(),
                methods,
                u.getAvatarKey() == null ? u.getGooglePictureUrl() : "/api/auth/me/avatar",
                u.getAuthorizationVersion(),
                u.getEmailVerifiedAt(),
                null);
    }
}
