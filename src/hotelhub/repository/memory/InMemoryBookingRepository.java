package hotelhub.repository.memory;

import hotelhub.model.booking.Booking;
import hotelhub.model.value.BookingId;
import hotelhub.model.value.DateRange;
import hotelhub.model.value.RoomNumber;
import hotelhub.repository.BookingRepository;

import java.util.List;

public class InMemoryBookingRepository
        extends InMemoryRepository<Booking, BookingId>
        implements BookingRepository {

    private long sequence = 0;

    @Override
    protected BookingId getId(Booking entity) {
        return entity.id();
    }

    @Override
    public synchronized BookingId nextId() {
        sequence = Math.incrementExact(sequence);
        return BookingId.of(sequence);
    }

    @Override
    public synchronized void save(Booking entity) {

        super.save(entity);

        sequence = Math.max(
                sequence,
                entity.id().value()
        );
    }

    @Override
    public List<Booking> findBlocking(
            RoomNumber room,
            DateRange stay) {

        return findAll().stream()
                .filter(booking ->
                        booking.room().number().equals(room))
                .filter(booking ->
                        booking.status().holdsRoom())
                .filter(booking ->
                        booking.stay().overlaps(stay))
                .toList();
    }
}