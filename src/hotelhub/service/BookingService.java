package hotelhub.service;

import hotelhub.event.BookingEvent;
import hotelhub.event.BookingEventPublisher;
import hotelhub.event.BookingEventType;
import hotelhub.exception.EntityNotFoundException;
import hotelhub.exception.RoomNotAvailableException;
import hotelhub.exception.UndoNotAllowedException;
import hotelhub.model.booking.Booking;
import hotelhub.model.booking.BookingBuilder;
import hotelhub.model.booking.BookingAction;
import hotelhub.model.booking.BookingStatus;
import hotelhub.model.guest.Guest;
import hotelhub.model.room.Room;
import hotelhub.model.value.BookingId;
import hotelhub.model.value.BookingRequest;
import hotelhub.model.value.DateRange;
import hotelhub.model.value.Money;
import hotelhub.repository.BookingRepository;
import hotelhub.repository.GuestRepository;

import java.time.Clock;
import java.util.List;
import java.util.Objects;

public class BookingService {

    private final BookingRepository bookingRepository;
    private final GuestRepository guestRepository;
    private final RoomService roomService;
    private final PricingService pricingService;
    private final BookingEventPublisher publisher;
    private final Clock clock;

    public BookingService(
            BookingRepository bookingRepository,
            GuestRepository guestRepository,
            RoomService roomService,
            PricingService pricingService,
            BookingEventPublisher publisher) {

        this(
                bookingRepository,
                guestRepository,
                roomService,
                pricingService,
                publisher,
                Clock.systemUTC()
        );
    }

    public BookingService(
            BookingRepository bookingRepository,
            GuestRepository guestRepository,
            RoomService roomService,
            PricingService pricingService,
            BookingEventPublisher publisher,
            Clock clock) {

        this.bookingRepository = bookingRepository;
        this.guestRepository = guestRepository;
        this.roomService = roomService;
        this.pricingService = pricingService;
        this.publisher = publisher;
        this.clock = Objects.requireNonNull(clock);
    }

    public Booking create(BookingRequest request) {

        synchronized (bookingRepository) {

            Guest guest = guestRepository
                    .findById(request.guestEmail())
                    .orElseThrow(() ->
                            new EntityNotFoundException(
                                    "Guest not found"
                            ));

            Room room = roomService.find(
                    request.roomNumber()
            );

            DateRange stay = DateRange.of(
                    request.checkIn(),
                    request.checkOut()
            );

            assertAvailable(room, stay);

            Money total = pricingService.quote(
                    room,
                    stay,
                    guest.membership(),
                    request.extras()
            );

            Booking booking = new BookingBuilder()
                    .id(bookingRepository.nextId())
                    .guest(guest)
                    .room(room)
                    .stay(stay)
                    .extras(request.extras())
                    .specialRequests(request.specialRequests())
                    .quotedTotal(total)
                    .build();

            bookingRepository.save(booking);

            publish(BookingEventType.CREATED, booking);

            return booking;
        }
    }

    public void reinstate(Booking booking) {

        synchronized (bookingRepository) {

            if (booking.status() != BookingStatus.PENDING) {

                throw new UndoNotAllowedException(
                        "Only pending bookings can be reinstated"
                );
            }

            if (bookingRepository
                    .findById(booking.id()).isPresent()) {

                throw new UndoNotAllowedException(
                        "Booking already exists"
                );
            }

            Room currentRoom = roomService.find(
                    booking.room().number()
            );

            assertAvailable(
                    currentRoom,
                    booking.stay()
            );

            bookingRepository.save(booking);

            publish(BookingEventType.CREATED, booking);
        }
    }

    public void discard(Booking booking) {

        synchronized (bookingRepository) {

            Booking current = find(booking.id());

            if (current != booking ||
                    current.status() != BookingStatus.PENDING) {

                throw new UndoNotAllowedException(
                        "Only an existing pending booking can be discarded"
                );
            }

            current.requireAllowed(BookingAction.DISCARD);

            current.discard();

            bookingRepository.delete(current.id());

            publish(
                    BookingEventType.CREATION_UNDONE,
                    booking
            );
        }
    }

    public Booking find(BookingId id) {

        synchronized (bookingRepository) {

            return bookingRepository.findById(id)
                    .orElseThrow(() ->
                            new EntityNotFoundException(
                                    "Booking not found: " + id
                            ));
        }
    }

    public List<Booking> listAll() {

        synchronized (bookingRepository) {

            return bookingRepository.findAll();
        }
    }

    private void assertAvailable(
            Room room,
            DateRange stay) {

        roomService.assertBookable(room);

        if (!bookingRepository
                .findBlocking(room.number(), stay)
                .isEmpty()) {

            throw new RoomNotAvailableException(
                    "Room already booked during this period"
            );
        }
    }

    private void publish(
            BookingEventType type,
            Booking booking) {

        publisher.publish(
                new BookingEvent(
                        type,
                        booking,
                        clock.instant(),
                        "BookingService"
                )
        );
    }
}