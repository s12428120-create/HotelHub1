package hotelhub.model.value;

import hotelhub.event.BookingEventType;

import java.time.Instant;
import java.util.Objects;

public final class AuditEntry {

    private final BookingId bookingId;
    private final Instant occurredAt;
    private final BookingEventType type;
    private final String origin;

    private AuditEntry(
            BookingId bookingId,
            Instant occurredAt,
            BookingEventType type,
            String origin) {

        this.bookingId = Objects.requireNonNull(bookingId);
        this.occurredAt = Objects.requireNonNull(occurredAt);
        this.type = Objects.requireNonNull(type);

        if (origin == null || origin.isBlank()) {
            throw new IllegalArgumentException("Origin cannot be empty");
        }

        this.origin = origin;
    }

    public static AuditEntry of(
            BookingId bookingId,
            Instant occurredAt,
            BookingEventType type,
            String origin) {

        return new AuditEntry(bookingId, occurredAt, type, origin);
    }

    public BookingId bookingId() {
        return bookingId;
    }

    public Instant occurredAt() {
        return occurredAt;
    }

    public BookingEventType type() {
        return type;
    }

    public String origin() {
        return origin;
    }
}
