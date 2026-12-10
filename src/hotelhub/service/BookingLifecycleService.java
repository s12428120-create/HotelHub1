
package hotelhub.service;

import hotelhub.event.BookingEvent;
import hotelhub.event.BookingEventPublisher;
import hotelhub.event.BookingEventType;

import hotelhub.exception.EntityNotFoundException;
import hotelhub.exception.InvalidBookingException;
import hotelhub.exception.RoomNotReadyException;
import hotelhub.exception.UndoNotAllowedException;

import hotelhub.model.booking.Booking;
import hotelhub.model.booking.BookingAction;
import hotelhub.model.booking.BookingStatus;

import hotelhub.model.room.Room;
import hotelhub.model.room.RoomStatus;

import hotelhub.model.value.BookingId;
import hotelhub.model.value.Money;

import hotelhub.payment.PaymentRecord;
import hotelhub.payment.RefundRecord;

import hotelhub.pricing.RefundPolicy;

import hotelhub.repository.BookingRepository;
import hotelhub.repository.HousekeepingTaskRepository;

import java.time.Clock;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Optional;
import java.util.Objects;

public class BookingLifecycleService {

    private final BookingRepository bookingRepository;
    private final RoomService roomService;
    private final PaymentService paymentService;
    private final RefundPolicy refundPolicy;
    private final BookingEventPublisher publisher;
    private final Clock clock;
    private final HousekeepingTaskRepository taskRepository;

    public BookingLifecycleService(
            BookingRepository bookingRepository,
            RoomService roomService,
            PaymentService paymentService,
            RefundPolicy refundPolicy,
            BookingEventPublisher publisher,
            Clock clock,
            HousekeepingTaskRepository taskRepository) {

        this.bookingRepository = bookingRepository;
        this.roomService = roomService;
        this.paymentService = paymentService;
        this.refundPolicy = refundPolicy;
        this.publisher = publisher;
        this.clock = Objects.requireNonNull(clock);

        this.taskRepository =
                Objects.requireNonNull(taskRepository);
    }

    public void pay(BookingId id) {

        synchronized (bookingRepository) {

            Booking booking = find(id);

            booking.requireAllowed(BookingAction.PAY);

            PaymentRecord payment =
                    paymentService.charge(booking);

            booking.pay(payment);

            bookingRepository.save(booking);

            publish(BookingEventType.CONFIRMED, booking);
        }
    }

    public void checkIn(BookingId id) {

        synchronized (bookingRepository) {

            Booking booking = find(id);

            booking.requireAllowed(BookingAction.CHECK_IN);

            Room room = currentRoom(booking);

            LocalDate today = LocalDate.now(clock);

            if (!booking.stay().checkIn().equals(today)) {

                throw new InvalidBookingException(
                        "Check-in is only allowed on the scheduled date"
                );
            }

            requireRoomStatus(room, RoomStatus.AVAILABLE);

            booking.checkIn(today);

            roomService.occupy(room);

            bookingRepository.save(booking);

            publish(BookingEventType.CHECKED_IN, booking);
        }
    }

    public void checkOut(BookingId id) {

        synchronized (bookingRepository) {

            Booking booking = find(id);

            booking.requireAllowed(BookingAction.CHECK_OUT);

            Room room = currentRoom(booking);

            requireRoomStatus(room, RoomStatus.OCCUPIED);

            booking.checkOut();

            roomService.checkOut(room);

            bookingRepository.save(booking);

            publish(BookingEventType.CHECKED_OUT, booking);
        }
    }

    public void cancel(BookingId id) {

        synchronized (bookingRepository) {

            Booking booking = find(id);

            booking.requireAllowed(BookingAction.CANCEL);

            Optional<RefundRecord> refund = Optional.empty();

            if (booking.payment().isPresent()) {

                long daysBeforeCheckIn =
                        ChronoUnit.DAYS.between(
                                LocalDate.now(clock),
                                booking.stay().checkIn()
                        );

                Money refundAmount = refundPolicy.refundFor(
                        booking.paidAmount(),
                        daysBeforeCheckIn,
                        booking.guest().membership()
                ).roundedHalfUp();

                if (refundAmount.amount().signum() < 0
                        || refundAmount.amount().compareTo(
                        booking.paidAmount().amount()) > 0) {

                    throw new InvalidBookingException(
                            "Invalid refund amount"
                    );
                }

                if (refundAmount.isPositive()) {

                    RefundRecord record = paymentService.refund(
                            booking.payment().get(),
                            refundAmount
                    );

                    refund = Optional.of(record);
                }
            }

            booking.cancel(refund);

            bookingRepository.save(booking);

            publish(BookingEventType.CANCELLED, booking);
        }
    }

    public void markNoShow(BookingId id) {

        synchronized (bookingRepository) {

            Booking booking = find(id);

            booking.requireAllowed(BookingAction.MARK_NO_SHOW);

            booking.markNoShow(LocalDate.now(clock));

            bookingRepository.save(booking);

            publish(BookingEventType.NO_SHOW, booking);
        }
    }

    public void undoCheckIn(BookingId id) {

        synchronized (bookingRepository) {

            Booking booking = find(id);

            requireBookingStatus(
                    booking,
                    BookingStatus.CHECKED_IN
            );

            Room room = currentRoom(booking);

            if (room.status() != RoomStatus.OCCUPIED) {

                throw new UndoNotAllowedException(
                        "Room is not occupied"
                );
            }

            booking.undoCheckIn();

            roomService.releaseOccupancy(room);

            bookingRepository.save(booking);

            publish(
                    BookingEventType.CHECK_IN_UNDONE,
                    booking
            );
        }
    }

    public void undoCheckOut(BookingId id) {

        synchronized (bookingRepository) {

            Booking booking = find(id);

            requireBookingStatus(
                    booking,
                    BookingStatus.CHECKED_OUT
            );

            Room room = currentRoom(booking);

            if (room.status() != RoomStatus.DIRTY) {

                throw new UndoNotAllowedException(
                        "Room is no longer dirty"
                );
            }

            boolean hasOpenTask = taskRepository
                    .findById(booking.id())
                    .filter(task -> task.isOpen())
                    .filter(task ->
                            task.roomNumber().equals(room.number()))
                    .isPresent();

            if (!hasOpenTask) {

                throw new UndoNotAllowedException(
                        "No open housekeeping task for this booking"
                );
            }

            assertNoOverlap(booking);

            booking.undoCheckOut();

            roomService.restoreOccupancy(room);

            bookingRepository.save(booking);

            publish(
                    BookingEventType.CHECK_OUT_UNDONE,
                    booking
            );
        }
    }

    public void undoCancel(BookingId id) {

        synchronized (bookingRepository) {

            Booking booking = find(id);

            requireBookingStatus(
                    booking,
                    BookingStatus.CANCELLED
            );

            if (booking.refund().isPresent()
                    && booking.refund().get().amount().isPositive()) {

                throw new UndoNotAllowedException(
                        "Cannot undo cancellation after a refund"
                );
            }

            Room room = currentRoom(booking);

            if (!room.isBookable()) {

                throw new UndoNotAllowedException(
                        "Room is not available for booking"
                );
            }

            assertNoOverlap(booking);

            booking.undoCancel();

            bookingRepository.save(booking);

            publish(
                    BookingEventType.CANCELLATION_UNDONE,
                    booking
            );
        }
    }

    private Booking find(BookingId id) {

        return bookingRepository.findById(id)
                .orElseThrow(() ->
                        new EntityNotFoundException(
                                "Booking not found: " + id
                        ));
    }

    private Room currentRoom(Booking booking) {

        return roomService.find(
                booking.room().number()
        );
    }

    private void assertNoOverlap(Booking booking) {

        boolean overlapping = bookingRepository
                .findBlocking(
                        booking.room().number(),
                        booking.stay()
                )
                .stream()
                .anyMatch(other ->
                        !other.id().equals(booking.id()));

        if (overlapping) {

            throw new UndoNotAllowedException(
                    "Room already booked during this period"
            );
        }
    }

    private void requireRoomStatus(
            Room room,
            RoomStatus expected) {

        if (room.status() != expected) {

            throw new RoomNotReadyException(
                    "Room must be in state " + expected
            );
        }
    }

    private void requireBookingStatus(
            Booking booking,
            BookingStatus expected) {

        if (booking.status() != expected) {

            throw new UndoNotAllowedException(
                    "Booking must be in state " + expected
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
                        "BookingLifecycleService"
                )
        );
    }
}
