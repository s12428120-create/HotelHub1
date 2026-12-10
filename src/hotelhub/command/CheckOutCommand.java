
package hotelhub.command;

import hotelhub.model.value.BookingId;
import hotelhub.service.BookingLifecycleService;

public class CheckOutCommand implements Command {

    private final BookingLifecycleService lifecycle;
    private final BookingId bookingId;

    public CheckOutCommand(
            BookingLifecycleService lifecycle,
            BookingId bookingId) {

        this.lifecycle = lifecycle;
        this.bookingId = bookingId;
    }

    @Override
    public void execute() {
        lifecycle.checkOut(bookingId);
    }

    @Override
    public void undo() {
        lifecycle.undoCheckOut(bookingId);
    }

    @Override
    public String description() {
        return "Check Out Booking: " + bookingId;
    }
}
