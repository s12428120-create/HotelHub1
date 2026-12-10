
package hotelhub.model.booking;

import hotelhub.exception.InvalidStateTransitionException;
import hotelhub.payment.PaymentRecord;
import hotelhub.payment.RefundRecord;

import java.time.LocalDate;
import java.util.Optional;
import java.util.Set;

public abstract class BookingState {

    public abstract BookingStatus status();

    public abstract Set<BookingAction> allowedActions();

    public void pay(Booking booking, PaymentRecord payment) {
        throw invalid("PAY");
    }

    public void checkIn(Booking booking, LocalDate today) {
        throw invalid("CHECK_IN");
    }

    public void checkOut(Booking booking) {
        throw invalid("CHECK_OUT");
    }

    public void cancel(Booking booking,
                       Optional<RefundRecord> refund) {
        throw invalid("CANCEL");
    }

    public void markNoShow(Booking booking, LocalDate today) {
        throw invalid("MARK_NO_SHOW");
    }

    public void discard(Booking booking) {
        throw invalid("DISCARD");
    }

    public void undoCheckIn(Booking booking) {
        throw invalid("UNDO_CHECK_IN");
    }

    public void undoCheckOut(Booking booking) {
        throw invalid("UNDO_CHECK_OUT");
    }

    public void undoCancel(Booking booking) {
        throw invalid("UNDO_CANCEL");
    }

    private InvalidStateTransitionException invalid(String action) {
        return new InvalidStateTransitionException(
                action + " is not allowed in state " + status()
        );
    }
}
