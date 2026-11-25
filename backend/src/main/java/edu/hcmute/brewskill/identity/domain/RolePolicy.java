package edu.hcmute.brewskill.identity.domain;

import java.util.Set;

public final class RolePolicy {
    private RolePolicy() {}

    public static Set<Role> requireCompatible(Set<Role> roles) {
        if (roles == null
                || roles.size() != 1
                || roles.stream().anyMatch(java.util.Objects::isNull)) {
            throw new IllegalArgumentException("Exactly one valid role is required.");
        }
        return Set.copyOf(roles);
    }

    public static Set<Role> requireActive(Set<Role> assigned, Set<Role> active) {
        requireCompatible(assigned);
        requireCompatible(active);
        if (!assigned.equals(active)) {
            throw new IllegalArgumentException("The active role must equal the assigned role.");
        }
        return Set.copyOf(active);
    }
}
