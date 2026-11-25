package edu.hcmute.brewskill.identity.dto;

import edu.hcmute.brewskill.identity.domain.Role;
import jakarta.validation.constraints.*;
import java.util.Set;

public record RoleSelection(@NotEmpty @Size(min = 1, max = 1) Set<@NotNull Role> roles) {}
