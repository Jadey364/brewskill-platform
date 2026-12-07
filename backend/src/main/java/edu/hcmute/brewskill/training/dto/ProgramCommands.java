package edu.hcmute.brewskill.training.dto;

import jakarta.validation.constraints.*;
import java.time.LocalDate;

public final class ProgramCommands {
    private ProgramCommands() {}

    public record Lifecycle(@NotNull @PositiveOrZero Long version, @NotBlank String action) {}

    public record Deadline(@NotNull @PositiveOrZero Long version, @NotNull LocalDate targetDate) {}

    public record Duplicate(
            @NotNull @PositiveOrZero Long version, @NotBlank @Size(max = 200) String name) {}
}
