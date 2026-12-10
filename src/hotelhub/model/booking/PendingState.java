package hotelhub.model.booking;

import hotelhub.payment.PaymentRecord;
import hotelhub.payment.RefundRecord;

import java.util.Optional;
import java.util.Set;

public class PendingState extends BookingState {

    @Override
    public BookingStatus status() {
        return BookingStatus.PENDING;
    }

    @Override
    public Set<BookingAction> allowedActions() {
        return Set.of(
                BookingAction.PAY,
                BookingAction.CANCEL,
                BookingAction.DISCARD
        );
    }

    @Override
    public void pay(Booking booking, PaymentRecord payment) {

        booking.requireCurrentState(this);

        booking.setPayment(payment);
        booking.setState(new ConfirmedState());
    }

    @Override
    public void cancel(Booking booking,
                       Optional<RefundRecord> refund) {

        booking.requireCurrentState(this);

        booking.setRefund(refund);
        booking.setState(new CancelledState(this));
    }

    @Override
    public void discard(Booking booking) {

        booking.requireCurrentState(this);

        // The BookingService removes the pending booking
        // from the repository.
    }
}