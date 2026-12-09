package hotelhub.event;

import hotelhub.model.booking.Booking;
import java.time.Instant;

public class BookingEvent {

    private final BookingEventType type;
    private final Booking booking;
    private final Instant occurredAt;
    private final String origin;

    public BookingEvent(BookingEventType type,
                        Booking booking,
                        Instant occurredAt,
                        String origin) {

        this.type = type;
        this.booking = booking;
        this.occurredAt = occurredAt;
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
