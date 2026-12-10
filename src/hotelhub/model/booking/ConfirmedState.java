package hotelhub.model.booking;

import hotelhub.exception.InvalidBookingException;
import hotelhub.payment.RefundRecord;

import java.time.LocalDate;
import java.util.Optional;
import java.util.Set;

public class ConfirmedState extends BookingState {

    @Override
    public BookingStatus status() {
        return BookingStatus.CONFIRMED;
    }

    @Override
    public Set<BookingAction> allowedActions() {
        return Set.of(
                BookingAction.CHECK_IN,
                BookingAction.CANCEL,
                BookingAction.MARK_NO_SHOW
        );
    }

    @Override
    public void checkIn(Booking booking, LocalDate today) {

        booking.requireCurrentState(this);

        if (!booking.stay().checkIn().equals(today)) {
            throw new InvalidBookingException(
                    "Check-in is only allowed on the scheduled date"
            );
        }

        booking.setState(new CheckedInState());
    }

    @Override
    public void cancel(Booking booking,
                       Optional<RefundRecord> refund) {

        booking.requireCurrentState(this);

        booking.setRefund(refund);
        booking.setState(new CancelledState(this));
    }

    @Override
    public void markNoShow(Booking booking, LocalDate today) {

        booking.requireCurrentState(this);

        if (today == null || today.isBefore(booking.stay().checkIn())) {
            throw new InvalidBookingException(
                    "Cannot mark no-show before check-in date"
            );
        }

        booking.setState(new NoShowState());
    }
}