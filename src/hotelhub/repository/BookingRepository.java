package hotelhub.repository;

import hotelhub.model.booking.Booking;
import hotelhub.model.value.BookingId;
import hotelhub.model.value.DateRange;
import hotelhub.model.value.RoomNumber;

import java.util.List;

public interface BookingRepository
        extends Repository<Booking, BookingId> {

    BookingId nextId();

    List<Booking> findBlocking(
            RoomNumber room,
            DateRange stay
    );
}