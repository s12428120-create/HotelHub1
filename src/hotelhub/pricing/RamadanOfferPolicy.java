package hotelhub.pricing;

import hotelhub.model.value.Money;

import java.math.BigDecimal;

public class RamadanOfferPolicy implements PricingPolicy {

    private static final BigDecimal FACTOR =
            new BigDecimal("0.85");

    @Override
    public String name() {
        return "Ramadan Offer";
    }

    @Override
    public Money applyAdjustments(Money subtotal, PricingContext context) {

        return subtotal.times(FACTOR);
    }
}