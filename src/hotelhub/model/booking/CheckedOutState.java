package hotelhub.model.booking;

import java.util.Set;

public class CheckedOutState extends BookingState {

    @Override
    public BookingStatus status() {
        return BookingStatus.CHECKED_OUT;
    }

    @Override
    public Set<BookingAction> allowedActions() {
        return Set.of();
    }

    @Override
    public void undoCheckOut(Booking booking) {

        booking.requireCurrentState(this);

        booking.setState(new CheckedInState());
    }
}