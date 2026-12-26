package io.github.vk999oss.cutoff;

import java.time.DayOfWeek;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.Set;

/** Works out which business day a payment is processed on. No framework code, so it is easy to test. */
public final class CutoffCalculator {

    private final LocalTime cutoff;
    private final ZoneId zone;
    private final Set<LocalDate> holidays;

    public CutoffCalculator(LocalTime cutoff, ZoneId zone, Set<LocalDate> holidays) {
        this.cutoff = cutoff;
        this.zone = zone;
        this.holidays = Set.copyOf(holidays);
    }

    /** A payment received exactly at the cutoff is late. */
    public LocalDate processingDate(Instant submittedAt) {
        ZonedDateTime local = submittedAt.atZone(zone);
        LocalDate date = local.toLocalDate();
        if (!local.toLocalTime().isBefore(cutoff)) {
            date = date.plusDays(1);
        }
        while (!isBusinessDay(date)) {
            date = date.plusDays(1);
        }
        return date;
    }

    public boolean isSameDay(Instant submittedAt) {
        return processingDate(submittedAt).equals(submittedAt.atZone(zone).toLocalDate());
    }

    private boolean isBusinessDay(LocalDate date) {
        DayOfWeek day = date.getDayOfWeek();
        return day != DayOfWeek.SATURDAY && day != DayOfWeek.SUNDAY && !holidays.contains(date);
    }
}
