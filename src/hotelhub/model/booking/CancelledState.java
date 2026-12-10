package hotelhub.model.booking;

import hotelhub.exception.UndoNotAllowedException;

import java.util.Optional;
import java.util.Set;

public class CancelledState extends BookingState {

    private final BookingState previous;

    public CancelledState(BookingState previous) {
        this.previous = previous;
    }

    @Override
    public BookingStatus status() {
        return BookingStatus.CANCELLED;
    }

    @Override
    public Set<BookingAction> allowedActions() {
        return Set.of();
    }

    @Override
    public void undoCancel(Booking booking) {

        booking.requireCurrentState(this);

        if (booking.refund().isPresent()
                && booking.refund().get().amount().isPositive()) {

            throw new UndoNotAllowedException(
                    "Cannot undo cancellation after a refund"
            );
        }

        booking.setRefund(Optional.empty());
        booking.setState(previous);
    }
}