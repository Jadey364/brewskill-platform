package edu.hcmute.brewskill.training;

import static org.assertj.core.api.Assertions.*;

import edu.hcmute.brewskill.training.domain.TrainingValidation;
import edu.hcmute.brewskill.training.dto.ProgramInput;
import edu.hcmute.brewskill.training.entity.TrainingProgram;
import edu.hcmute.brewskill.training.service.TrainingFailure;
import java.time.*;
import java.util.*;
import org.junit.jupiter.api.Test;

class TrainingValidationTest {
    @Test
    void aggregateTouchAdvancesAtLeastOneMillisecondEvenForNearOrRegressingClock() {
        var now = Instant.parse("2026-12-01T00:00:00Z");
        var program = new TrainingProgram("P", "", LocalDate.of(2026, 12, 1), 1L, 2L, now);
        program.linkSkill(1L, now.plusNanos(1));
        assertThat(program.getUpdatedAt()).isEqualTo(now.plusMillis(1));
        program.enroll(3L, 1L, now.minusSeconds(1));
        assertThat(program.getUpdatedAt()).isEqualTo(now.plusMillis(2));
        assertThat(program.getVersion()).isZero();
    }

    private ProgramInput input(
            String name, List<Long> skills, List<Long> baristas, LocalDate date, Long version) {
        return new ProgramInput(name, null, date, 1L, skills, baristas, version);
    }

    @Test
    void validatesApprovedRequiredMessagesAndBounds() {
        var date = LocalDate.of(2000, 1, 1);
        assertThatThrownBy(
                        () ->
                                TrainingValidation.program(
                                        input(" ", List.of(1L), List.of(2L), date, null), false))
                .hasMessage("Program Name is required.");
        assertThatThrownBy(
                        () ->
                                TrainingValidation.program(
                                        input("P", List.of(), List.of(2L), date, null), false))
                .hasMessage("A training program must have at least one competency linked.");
        assertThatThrownBy(
                        () ->
                                TrainingValidation.program(
                                        input("P", List.of(1L), List.of(), date, null), false))
                .hasMessage("Please assign at least one Barista.");
        for (var ids :
                List.of(List.of(0L), List.of(-1L), List.of(1L, 1L), Collections.nCopies(1001, 1L)))
            assertThatThrownBy(
                            () ->
                                    TrainingValidation.program(
                                            input("P", ids, List.of(2L), date, null), false))
                    .isInstanceOf(TrainingFailure.class);
        assertThatThrownBy(
                        () ->
                                TrainingValidation.program(
                                        input(
                                                "x".repeat(201),
                                                List.of(1L),
                                                List.of(2L),
                                                date,
                                                null),
                                        false))
                .isInstanceOf(TrainingFailure.class);
        assertThatThrownBy(() -> TrainingValidation.description("x".repeat(2001)))
                .isInstanceOf(TrainingFailure.class);
        assertThatThrownBy(
                        () ->
                                TrainingValidation.program(
                                        input("P", List.of(1L), List.of(2L), null, null), false))
                .hasMessage("Target Date is required.");
        assertThatCode(
                        () ->
                                TrainingValidation.program(
                                        input(" P ", List.of(1L), List.of(2L), date, null), false))
                .doesNotThrowAnyException();
        assertThat(TrainingValidation.name(" P ")).isEqualTo("P");
    }

    @Test
    void versionsAreEditPreconditionsAndInitialAggregateCannotBeEmpty() {
        var date = LocalDate.now();
        assertThatThrownBy(
                        () ->
                                TrainingValidation.program(
                                        input("P", List.of(1L), List.of(2L), date, 0L), false))
                .isInstanceOf(TrainingFailure.class);
        assertThatThrownBy(
                        () ->
                                TrainingValidation.program(
                                        input("P", List.of(1L), List.of(2L), date, null), true))
                .isInstanceOf(TrainingFailure.class);
        assertThatThrownBy(
                        () ->
                                TrainingValidation.program(
                                        input("P", List.of(1L), List.of(2L), date, -1L), true))
                .isInstanceOf(TrainingFailure.class);
        var p = new TrainingProgram("P", null, date, 1L, 2L, Instant.now());
        assertThatThrownBy(p::validateActiveAssociations)
                .hasMessage("A training program must have at least one competency linked.");
        p.linkSkill(1L, Instant.now());
        assertThatThrownBy(p::validateActiveAssociations)
                .hasMessage("Please assign at least one Barista.");
        p.enroll(3L, 1L, Instant.now());
        p.validateActiveAssociations();
        assertThatThrownBy(() -> p.retireSkill(1L, Instant.now()))
                .isInstanceOf(TrainingFailure.class);
        assertThatThrownBy(() -> p.retireEnrollment(3L, Instant.now()))
                .isInstanceOf(TrainingFailure.class);
        assertThat(p.getStatus()).isEqualTo("ACTIVE");
    }

    @Test
    void reactivationCannotExceedTheApprovedActiveAssociationLimit() {
        var now = Instant.now();
        var p = new TrainingProgram("P", "", LocalDate.now(), 1L, 1L, now);
        p.linkSkill(1L, now);
        p.linkSkill(2L, now);
        p.retireSkill(1L, now);
        p.enroll(1L, 1L, now);
        p.enroll(2L, 1L, now);
        p.retireEnrollment(1L, now);
        for (long i = 3; i <= 1001; i++) {
            p.linkSkill(i, now);
            p.enroll(i, 1L, now);
        }
        assertThatThrownBy(() -> p.linkSkill(1L, now)).isInstanceOf(TrainingFailure.class);
        assertThatThrownBy(() -> p.enroll(1L, 1L, now)).isInstanceOf(TrainingFailure.class);
    }

    @Test
    void completeBoundedReplacementsDoNotFailOnTemporaryAssociationCounts() {
        var now = Instant.now();
        var p = new TrainingProgram("P", "", LocalDate.now(), 1L, 1L, now);
        for (long id = 1; id <= 1000; id++) {
            p.linkSkill(id, now);
            p.enroll(id, 1L, now);
        }
        var desired = java.util.stream.LongStream.rangeClosed(2001, 3000).boxed().toList();
        p.synchronizeSkills(desired, now.plusSeconds(1));
        var activated = p.synchronizeEnrollments(desired, 1L, now.plusSeconds(1));
        assertThat(
                        p.getSkills().stream()
                                .filter(
                                        edu.hcmute.brewskill.training.entity.ProgramSkill
                                                ::isActive))
                .hasSize(1000);
        assertThat(
                        p.getEnrollments().stream()
                                .filter(
                                        edu.hcmute.brewskill.training.entity.ProgramEnrollment
                                                ::isActive))
                .hasSize(1000);
        assertThat(p.getSkills()).hasSize(2000);
        assertThat(p.getEnrollments()).hasSize(2000);
        assertThat(activated).hasSize(1000);
        p.validateActiveAssociations();
    }
}
