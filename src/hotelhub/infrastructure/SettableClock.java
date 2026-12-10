package hotelhub.infrastructure;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;

public class SettableClock extends Clock {

    private final ZoneId zone;
    private Instant instant;

    public SettableClock() {
        this(ZoneId.systemDefault());
    }

    public SettableClock(ZoneId zone) {
        this.zone = zone;
    }

    public void setDate(LocalDate date) {
        this.instant = date.atStartOfDay(zone).toInstant();
    }

    @Override
    public Instant instant() {
        if (instant == null) {
            return Instant.now();
        }

        return instant;
    }

    @Override
    public ZoneId getZone() {
        return zone;
    }

    @Override
    public Clock withZone(ZoneId zone) {
        SettableClock clock = new SettableClock(zone);
        clock.instant = this.instant;
        return clock;
    }
}