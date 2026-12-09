package hotelhub.model.room;

import hotelhub.model.value.Money;
import hotelhub.model.value.RoomNumber;
import java.math.BigDecimal;

public class SuiteRoom extends Room {

    private static final BigDecimal RATE_PER_NIGHT =
            new BigDecimal("150.00");

    private static final BigDecimal BUTLER_PER_NIGHT =
            new BigDecimal("30.00");

    private static final BigDecimal WELCOME_BASKET =
            new BigDecimal("25.00");

    public SuiteRoom(RoomNumber number, RoomStatus status) {
        super(number, status);
    }

    @Override
    public String typeCode() {
        return "SUITE";
    }

    @Override
    public Money roomCharge(int nights) {

        Money price = Money.of(RATE_PER_NIGHT);
        Money butler = Money.of(BUTLER_PER_NIGHT);
        Money basket = Money.of(WELCOME_BASKET);

        Money total = price.plus(butler);
        total = total.times(BigDecimal.valueOf(nights));

        return total.plus(basket);
    }
}