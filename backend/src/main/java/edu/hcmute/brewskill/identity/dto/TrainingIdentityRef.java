package edu.hcmute.brewskill.identity.dto;

import edu.hcmute.brewskill.identity.domain.Role;

/** Internal safe reference; account internals never leave Identity. */
public record TrainingIdentityRef(
        Long id, String fullName, String email, Role role, boolean eligible) {}
