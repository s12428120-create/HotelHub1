package hotelhub.command;

import hotelhub.model.booking.Booking;
import hotelhub.model.value.BookingRequest;
import hotelhub.service.BookingService;

import java.util.Optional;

public class CreateBookingCommand implements Command {

    private final BookingService bookingService;
    private final BookingRequest request;

    private Optional<Booking> created = Optional.empty();

    public CreateBookingCommand(
            BookingService bookingService,
            BookingRequest request) {

        this.bookingService = bookingService;
        this.request = request;
    }

    @Override
    public void execute() {

        if (created.isEmpty()) {

            Booking booking = bookingService.create(request);

            created = Optional.of(booking);

        } else {

            bookingService.reinstate(created.get());
        }
    }

    @Override
    public void undo() {

        if (created.isPresent()) {
            bookingService.discard(created.get());
        }
    }

    @Override
    public String description() {
        return "Create Booking";
    }
}
