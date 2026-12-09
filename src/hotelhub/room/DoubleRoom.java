package hotelhub.room;

import java.math.BigDecimal;

public class DoubleRoom extends Room {

    private static final BigDecimal PRICE = new BigDecimal("80.00");
    private static final BigDecimal BREAKFAST = new BigDecimal("10.00");

    public DoubleRoom(int number, RoomStatus status) {
        super(number, status);
    }

    @Override
    public BigDecimal calculatePrice(int nights) {
        BigDecimal total = PRICE.add(BREAKFAST);
        return total.multiply(BigDecimal.valueOf(nights));
    }
}