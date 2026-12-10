package hotelhub.pricing;

import hotelhub.model.room.Room;
import hotelhub.model.value.DateRange;
import hotelhub.model.value.Money;

public class RoomPriceCalculator implements PriceCalculator {

    private final Room room;
    private final DateRange stay;

    public RoomPriceCalculator(Room room, DateRange stay) {
        this.room = room;
        this.stay = stay;
    }

    @Override
    public Money subtotal() {
        return room.roomCharge(stay.nights());
    }
}