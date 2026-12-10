package hotelhub.model.booking;

import hotelhub.exception.InvalidBookingException;
import hotelhub.model.guest.Guest;
import hotelhub.model.room.Room;
import hotelhub.model.value.BookingId;
import hotelhub.model.value.DateRange;
import hotelhub.model.value.Money;
import hotelhub.pricing.ExtraService;

import java.util.Set;

public class BookingBuilder {

    private BookingId id;
    private Guest guest;
    private Room room;
    private DateRange stay;
    private Money quotedTotal;

    private Set<ExtraService> extras = Set.of();
    private String specialRequests = "";

    public BookingBuilder id(BookingId id) {
        this.id = id;
        return this;
    }

    public BookingBuilder guest(Guest guest) {
        this.guest = guest;
        return this;
    }

    public BookingBuilder room(Room room) {
        this.room = room;
        return this;
    }

    public BookingBuilder stay(DateRange stay) {
        this.stay = stay;
        return this;
    }

    public BookingBuilder quotedTotal(Money total) {
        this.quotedTotal = total;
        return this;
    }

    public BookingBuilder extras(Set<ExtraService> extras) {
        this.extras = extras == null
                ? Set.of()
                : Set.copyOf(extras);

        return this;
    }

    public BookingBuilder specialRequests(String text) {
        this.specialRequests = text == null ? "" : text;
        return this;
    }

    public Booking build() {

        if (id == null) {
            throw new InvalidBookingException(
                    "Booking ID is required"
            );
        }

        if (guest == null) {
            throw new InvalidBookingException(
                    "Guest is required"
            );
        }

        if (room == null) {
            throw new InvalidBookingException(
                    "Room is required"
            );
        }

        if (stay == null) {
            throw new InvalidBookingException(
                    "Stay date range is required"
            );
        }

        if (quotedTotal == null) {
            throw new InvalidBookingException(
                    "Quoted total is required"
            );
        }

        return new Booking(
                id,
                guest,
                room,
                stay,
                quotedTotal,
                extras,
                specialRequests
        );
    }
}