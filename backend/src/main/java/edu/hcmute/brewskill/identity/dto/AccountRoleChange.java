package edu.hcmute.brewskill.identity.dto;

import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import edu.hcmute.brewskill.identity.domain.Role;
import jakarta.validation.constraints.*;

public record AccountRoleChange(
        @NotNull
                @PositiveOrZero
                @JsonDeserialize(using = AccountStatusChange.VersionDeserializer.class)
                Long version,
        @NotNull Role role,
        @NotBlank @Size(max = 500) String reason) {}
