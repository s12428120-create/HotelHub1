package hotelhub.pricing;

import hotelhub.model.value.DateRange;

public enum ExtraService {

    EXTRA_BED {
        @Override
        public PriceCalculator decorate(PriceCalculator base, DateRange stay) {
            return new ExtraBedDecorator(base, stay);
        }
    },

    AIRPORT_PICKUP {
        @Override
        public PriceCalculator decorate(PriceCalculator base, DateRange stay) {
            return new AirportPickupDecorator(base, stay);
        }
    },

    LATE_CHECKOUT {
        @Override
        public PriceCalculator decorate(PriceCalculator base, DateRange stay) {
            return new LateCheckoutDecorator(base, stay);
        }
    };

    public abstract PriceCalculator decorate(
            PriceCalculator base, DateRange stay);
}