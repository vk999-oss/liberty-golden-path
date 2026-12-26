package io.github.vk999oss.cutoff;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.Set;
import org.junit.jupiter.api.Test;

class CutoffCalculatorTest {

    private final CutoffCalculator calculator = new CutoffCalculator(
            LocalTime.of(17, 0), ZoneId.of("America/New_York"), Set.of(LocalDate.of(2026, 5, 25)));

    private void expect(String submittedAt, String processingDate) {
        assertEquals(LocalDate.parse(processingDate), calculator.processingDate(Instant.parse(submittedAt)));
    }

    @Test
    void beforeCutoffIsSameDay() {
        expect("2026-03-02T21:59:59Z", "2026-03-02"); // Monday 16:59:59 in New York
        assertTrue(calculator.isSameDay(Instant.parse("2026-03-02T21:59:59Z")));
    }

    @Test
    void exactlyAtCutoffIsNextDay() {
        expect("2026-03-02T22:00:00Z", "2026-03-03");
        assertFalse(calculator.isSameDay(Instant.parse("2026-03-02T22:00:00Z")));
    }

    @Test
    void fridayEveningMovesToMonday() {
        expect("2026-03-06T23:00:00Z", "2026-03-09");
    }

    @Test
    void holidayAfterWeekendIsSkipped() {
        expect("2026-05-23T15:00:00Z", "2026-05-26"); // Saturday before a Monday holiday
    }

    @Test
    void daylightSavingChangesTheUtcCutoff() {
        expect("2026-03-09T21:30:00Z", "2026-03-10"); // 17:30 local after the clocks change
    }
}
