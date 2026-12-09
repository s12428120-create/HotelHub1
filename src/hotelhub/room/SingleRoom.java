package hotelhub.room;

import java.math.BigDecimal;

public class SingleRoom extends Room {

    private static final BigDecimal PRICE =
            new BigDecimal("50.00");

    public SingleRoom(int number, RoomStatus status) {
        super(number, status);
    }

    @Override
    public BigDecimal calculatePrice(int nights) {

        BigDecimal numberOfNights = BigDecimal.valueOf(nights);

        BigDecimal total = PRICE.multiply(numberOfNights);

        return total;
    }
}
