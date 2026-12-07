package edu.hcmute.brewskill.training;

import static org.assertj.core.api.Assertions.*;

import edu.hcmute.brewskill.training.domain.*;
import edu.hcmute.brewskill.training.service.TrainingFailure;
import java.time.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class TrainingEnhancementDomainTest {
    final Clock clock =
            Clock.fixed(Instant.parse("2026-12-06T23:30:00Z"), ZoneId.of("Asia/Ho_Chi_Minh"));

    @ParameterizedTest
    @CsvSource({
        "DRAFT,PUBLISH,ACTIVE",
        "ACTIVE,COMPLETE,COMPLETED",
        "ACTIVE,CANCEL,CANCELLED",
        "COMPLETED,ARCHIVE,ARCHIVED",
        "CANCELLED,ARCHIVE,ARCHIVED"
    })
    void permitsOnlyApprovedLifecycleEdges(String before, String action, String after) {
        assertThat(ProgramLifecycle.valueOf(before).transition(action))
                .isEqualTo(ProgramLifecycle.valueOf(after));
    }

    @Test
    void everyOtherLifecycleEdgeFailsClosed() {
        for (var state : ProgramLifecycle.values())
            for (String action : new String[] {"PUBLISH", "COMPLETE", "CANCEL", "ARCHIVE"}) {
                boolean valid =
                        state == ProgramLifecycle.DRAFT && action.equals("PUBLISH")
                                || state == ProgramLifecycle.ACTIVE
                                        && (action.equals("COMPLETE") || action.equals("CANCEL"))
                                || (state == ProgramLifecycle.COMPLETED
                                                || state == ProgramLifecycle.CANCELLED)
                                        && action.equals("ARCHIVE");
                if (!valid)
                    assertThatThrownBy(() -> state.transition(action))
                            .isInstanceOf(TrainingFailure.class);
            }
    }

    @ParameterizedTest
    @CsvSource({
        "2026-12-05,OVERDUE,-1",
        "2026-12-06,DUE_SOON,0",
        "2026-12-09,DUE_SOON,3",
        "2026-12-10,ON_SCHEDULE,4"
    })
    void deadlineUsesInclusiveThreeDayBoundaryAndUtcRatherThanClockZone(
            String target, String status, long days) {
        var result = DeadlinePolicy.indicator(LocalDate.parse(target), clock);
        assertThat(result.status()).isEqualTo(status);
        assertThat(result.remainingDays()).isEqualTo(days);
    }

    @Test
    void absentDeadlineAndInvalidDateRangeAreExplicit() {
        assertThat(DeadlinePolicy.indicator(null, clock).status()).isEqualTo("UNSCHEDULED");
        assertThat(DeadlinePolicy.indicator(null, clock).remainingDays()).isNull();
        assertThatThrownBy(
                        () ->
                                DeadlinePolicy.dates(
                                        LocalDate.of(2026, 12, 7), LocalDate.of(2026, 12, 6)))
                .isInstanceOf(TrainingFailure.class);
    }
}
