package hotelhub.model.value;

import hotelhub.exception.InvalidBookingException;

public final class BookingId {

    private final long value;

    private BookingId(long value) {
        this.value = value;
    }

    public static BookingId of(long value) {

        if (value <= 0) {
            throw new InvalidBookingException(
                    "Invalid booking ID: " + value);
        }

        return new BookingId(value);
    }

    public long value() {
        return value;
    }

    @Override
    public boolean equals(Object obj) {

        if (this == obj) {
            return true;
        }

        if (obj == null || getClass() != obj.getClass()) {
            return false;
        }

        BookingId other = (BookingId) obj;

        return value == other.value;
    }

    @Override
    public int hashCode() {
        return Long.hashCode(value);
    }

    @Override
    public String toString() {
        return String.valueOf(value);
    }
}