package io.github.vk999oss.cutoff;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.Arrays;
import java.util.stream.Collectors;
import org.eclipse.microprofile.config.inject.ConfigProperty;

/** Settings come from the environment (CUTOFF_TIME, CUTOFF_ZONE, CUTOFF_HOLIDAYS), so one image runs everywhere. */
@ApplicationScoped
public class CutoffSettings {

    @Inject
    @ConfigProperty(name = "cutoff.time", defaultValue = "17:00")
    String time;

    @Inject
    @ConfigProperty(name = "cutoff.zone", defaultValue = "America/New_York")
    String zone;

    @Inject
    @ConfigProperty(name = "cutoff.holidays", defaultValue = "none")
    String holidays;

    /** Throws if a setting is invalid. The readiness check calls this, so a bad value never receives traffic. */
    public CutoffCalculator calculator() {
        return new CutoffCalculator(LocalTime.parse(time), ZoneId.of(zone),
                "none".equals(holidays) ? java.util.Set.of()
                        : Arrays.stream(holidays.split(",")).map(String::trim).map(LocalDate::parse)
                                .collect(Collectors.toSet()));
    }
}
