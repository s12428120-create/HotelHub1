package hotelhub.pricing;

import hotelhub.model.value.DateRange;
import hotelhub.model.value.Money;

public abstract class ExtraDecorator implements PriceCalculator {

    protected final PriceCalculator wrapped;
    protected final DateRange stay;

    public ExtraDecorator(PriceCalculator wrapped, DateRange stay) {
        this.wrapped = wrapped;
        this.stay = stay;
    }

    @Override
    public Money subtotal() {
        return wrapped.subtotal().plus(extraCharge());
    }

    protected abstract Money extraCharge();
}