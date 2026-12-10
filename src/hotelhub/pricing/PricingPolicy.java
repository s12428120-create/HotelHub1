package hotelhub.pricing;

import hotelhub.model.value.Money;

public interface PricingPolicy {

    String name();

    Money applyAdjustments(Money subtotal, PricingContext context);
}