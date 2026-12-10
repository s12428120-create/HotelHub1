
package hotelhub.event;

import hotelhub.model.booking.Booking;

import java.time.Instant;
import java.util.Objects;

public final class BookingEvent {

    private final BookingEventType type;
    private final Booking booking;
    private final Instant occurredAt;
    private final String origin;

    public BookingEvent(
            BookingEventType type,
            Booking booking,
            Instant occurredAt,
            String origin) {

        this.type = Objects.requireNonNull(type);
        this.booking = Objects.requireNonNull(booking);
        this.occurredAt = Objects.requireNonNull(occurredAt);

        if (origin == null || origin.isBlank()) {
            throw new IllegalArgumentException(
                    "Origin cannot be empty"
            );
        }

        this.origin = origin;
    }

    public BookingEventType type() {
        return type;
    }

    public Booking booking() {
        return booking;
    }

    public Instant occurredAt() {
        return occurredAt;
    }

    public String origin() {
        return origin;
    }
}
