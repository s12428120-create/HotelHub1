
package hotelhub.command;

import hotelhub.model.value.BookingId;
import hotelhub.service.BookingLifecycleService;

public class CancelBookingCommand implements Command {

    private final BookingLifecycleService lifecycle;
    private final BookingId bookingId;

    public CancelBookingCommand(
            BookingLifecycleService lifecycle,
            BookingId bookingId) {

        this.lifecycle = lifecycle;
        this.bookingId = bookingId;
    }

    @Override
    public void execute() {
        lifecycle.cancel(bookingId);
    }

    @Override
    public void undo() {
        lifecycle.undoCancel(bookingId);
    }

    @Override
    public String description() {
        return "Cancel Booking: " + bookingId;
    }
}
