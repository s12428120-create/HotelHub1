package hotelhub.pricing;

import hotelhub.model.value.DateRange;
import hotelhub.model.value.Money;

import java.math.BigDecimal;

public class LateCheckoutDecorator extends ExtraDecorator {

    public LateCheckoutDecorator(PriceCalculator wrapped, DateRange stay) {
        super(wrapped, stay);
    }

    @Override
    protected Money extraCharge() {
        return Money.of(new BigDecimal("25.00"));
    }
}