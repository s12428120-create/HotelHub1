package hotelhub.model.room;

import hotelhub.model.value.Money;
import hotelhub.model.value.RoomNumber;
import java.math.BigDecimal;

public class DoubleRoom extends Room {

    private static final BigDecimal RATE_PER_NIGHT =
            new BigDecimal("80.00");

    private static final BigDecimal BREAKFAST_PER_NIGHT =
            new BigDecimal("10.00");

    public DoubleRoom(RoomNumber number, RoomStatus status) {
        super(number, status);
    }

    @Override
    public String typeCode() {
        return "DOUBLE";
    }

    @Override
    public Money roomCharge(int nights) {

        Money price = Money.of(RATE_PER_NIGHT);
        Money breakfast = Money.of(BREAKFAST_PER_NIGHT);

        Money total = price.plus(breakfast);

        return total.times(BigDecimal.valueOf(nights));
    }
}