package hotelhub.pricing;

import hotelhub.model.value.Money;

import java.math.BigDecimal;

public class StandardPricingPolicy implements PricingPolicy {

    private static final BigDecimal SUMMER_FACTOR =
            new BigDecimal("1.20");

    private static final BigDecimal LONG_STAY_FACTOR =
            new BigDecimal("0.90");

    private static final int LONG_STAY_MIN_NIGHTS = 7;

    @Override
    public String name() {
        return "Standard";
    }

    @Override
    public Money applyAdjustments(Money subtotal, PricingContext context) {

        Money total = subtotal;

        int month = context.checkIn().getMonthValue();

        if (month == 7 || month == 8) {
            total = total.times(SUMMER_FACTOR);
        }

        if (context.nights() >= LONG_STAY_MIN_NIGHTS) {
            total = total.times(LONG_STAY_FACTOR);
        }

        total = total.times(
                context.membership().discountFactor());

        return total;
    }
}