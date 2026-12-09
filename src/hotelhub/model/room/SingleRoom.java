package hotelhub.model.room;

import hotelhub.model.value.Money;
import hotelhub.model.value.RoomNumber;
import java.math.BigDecimal;

public class SingleRoom extends Room {

    private static final BigDecimal RATE_PER_NIGHT =
            new BigDecimal("50.00");

    public SingleRoom(RoomNumber number, RoomStatus status) {
        super(number, status);
    }

    @Override
    public String typeCode() {
        return "SINGLE";
    }

    @Override
    public Money roomCharge(int nights) {
        return Money.of(RATE_PER_NIGHT)
                .times(BigDecimal.valueOf(nights));
    }
}