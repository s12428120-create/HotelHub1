package hotelhub.pricing;

import hotelhub.model.value.DateRange;
import hotelhub.model.value.Money;

import java.math.BigDecimal;

public class AirportPickupDecorator extends ExtraDecorator {

    public AirportPickupDecorator(PriceCalculator wrapped, DateRange stay) {
        super(wrapped, stay);
    }

    @Override
    protected Money extraCharge() {
        return Money.of(new BigDecimal("20.00"));
    }
}