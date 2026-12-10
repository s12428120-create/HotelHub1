package hotelhub.model.value;

import hotelhub.pricing.ExtraService;

import java.time.LocalDate;
import java.util.Set;

public record BookingRequest(
        Email guestEmail,
        RoomNumber roomNumber,
        LocalDate checkIn,
        LocalDate checkOut,
        Set<ExtraService> extras,
        String specialRequests
) {

    public BookingRequest {

        extras = extras == null
                ? Set.of()
                : Set.copyOf(extras);

        specialRequests = specialRequests == null
                ? ""
                : specialRequests;
    }
}