package hotelhub.pricing;

import hotelhub.model.value.Money;

public interface PriceCalculator {

    Money subtotal();
}