package hotelhub.pricing;

import hotelhub.model.value.DateRange;
import hotelhub.model.value.Money;

import java.math.BigDecimal;

public class ExtraBedDecorator extends ExtraDecorator {

    public ExtraBedDecorator(PriceCalculator wrapped, DateRange stay) {
        super(wrapped, stay);
    }

    @Override
    protected Money extraCharge() {
        return Money.of(new BigDecimal("15.00")).times(BigDecimal.valueOf(stay.nights()));
    }
}