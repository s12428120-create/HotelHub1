package hotelhub.command;

import hotelhub.model.value.BookingId;
import hotelhub.service.BookingLifecycleService;

public class CheckInCommand implements Command {

    private final BookingLifecycleService lifecycle;
    private final BookingId bookingId;

    public CheckInCommand(
            BookingLifecycleService lifecycle,
            BookingId bookingId) {

        this.lifecycle = lifecycle;
        this.bookingId = bookingId;
    }

    @Override
    public void execute() {
        lifecycle.checkIn(bookingId);
    }

    @Override
    public void undo() {
        lifecycle.undoCheckIn(bookingId);
    }

    @Override
    public String description() {
        return "Check In Booking: " + bookingId;
    }
}
