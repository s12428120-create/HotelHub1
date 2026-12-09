package hotelhub.room;

import java.math.BigDecimal;

public class SuiteRoom extends Room {

    private static final BigDecimal PRICE = new BigDecimal("150.00");
    private static final BigDecimal BUTLER = new BigDecimal("30.00");
    private static final BigDecimal BASKET = new BigDecimal("25.00");

    public SuiteRoom(int number, RoomStatus status) {
        super(number, status);
    }

    @Override
    public BigDecimal calculatePrice(int nights) {
        BigDecimal total = PRICE.add(BUTLER);
        total = total.multiply(BigDecimal.valueOf(nights));
        return total.add(BASKET);
    }
}