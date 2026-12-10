package hotelhub.model.booking;

import java.util.Set;

public class CheckedInState extends BookingState {

    @Override
    public BookingStatus status() {
        return BookingStatus.CHECKED_IN;
    }

    @Override
    public Set<BookingAction> allowedActions() {
        return Set.of(BookingAction.CHECK_OUT);
    }

    @Override
    public void checkOut(Booking booking) {

        booking.requireCurrentState(this);

        booking.setState(new CheckedOutState());
    }

    @Override
    public void undoCheckIn(Booking booking) {

        booking.requireCurrentState(this);

        booking.setState(new ConfirmedState());
    }
}