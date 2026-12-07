package edu.hcmute.brewskill.analytics;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import edu.hcmute.brewskill.analytics.domain.AnalyticsValidation;
import edu.hcmute.brewskill.analytics.service.AnalyticsFailure;
import java.time.LocalDate;
import java.util.Map;
import org.junit.jupiter.api.Test;

class AnalyticsValidationTest {

    @Test
    void rejectsUnknownQueryKeys() {
        AnalyticsValidation.queryKeys(Map.of("from", "2026-11-01"), "from", "to", "programId");
        assertThatThrownBy(() -> AnalyticsValidation.queryKeys(Map.of("userId", "1"), "from"))
                .isInstanceOfSatisfying(
                        AnalyticsFailure.class,
                        f -> {
                            assertThat(f.status()).isEqualTo(400);
                            assertThat(f.code()).isEqualTo("VALIDATION_ERROR");
                        });
    }

    @Test
    void searchIsBoundedLiteralAndCaseInsensitive() {
        assertThat(AnalyticsValidation.queryPattern("  MiLk%_! ", 0, 50)).isEqualTo("%milk!%!_!!%");
        assertThatThrownBy(() -> AnalyticsValidation.queryPattern("x".repeat(255), 0, 50))
                .isInstanceOf(AnalyticsFailure.class);
        assertThatThrownBy(() -> AnalyticsValidation.queryPattern("", -1, 50))
                .isInstanceOf(AnalyticsFailure.class);
        assertThatThrownBy(() -> AnalyticsValidation.queryPattern("", 0, 101))
                .isInstanceOf(AnalyticsFailure.class);
        assertThatThrownBy(() -> AnalyticsValidation.queryPattern("", Integer.MAX_VALUE, 100))
                .isInstanceOf(AnalyticsFailure.class);
    }

    @Test
    void datesMustBeValidIsoCalendarDatesAndOrdered() {
        assertThat(AnalyticsValidation.date("2026-11-01")).isEqualTo(LocalDate.of(2026, 11, 1));
        assertThat(AnalyticsValidation.date(null)).isNull();
        assertThatThrownBy(() -> AnalyticsValidation.date("2026-02-30"))
                .isInstanceOf(AnalyticsFailure.class);
        assertThatThrownBy(
                        () ->
                                AnalyticsValidation.range(
                                        LocalDate.of(2026, 11, 2), LocalDate.of(2026, 11, 1)))
                .isInstanceOf(AnalyticsFailure.class);
    }

    @Test
    void idsMustBePositive() {
        AnalyticsValidation.positive(1L);
        assertThatThrownBy(() -> AnalyticsValidation.positive(null))
                .isInstanceOf(AnalyticsFailure.class);
        assertThatThrownBy(() -> AnalyticsValidation.positive(0L))
                .isInstanceOf(AnalyticsFailure.class);
    }
}
