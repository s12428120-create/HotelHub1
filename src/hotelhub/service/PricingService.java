package hotelhub.service;

import hotelhub.model.room.Room;
import hotelhub.model.guest.MembershipLevel;
import hotelhub.model.value.DateRange;
import hotelhub.model.value.Money;
import hotelhub.pricing.*;

import java.math.BigDecimal;
import java.util.Set;

public class PricingService {

    private PricingPolicy activePolicy;
    private final BigDecimal vatMultiplier;

    public PricingService(PricingPolicy activePolicy,
                          BigDecimal vatMultiplier) {

        this.activePolicy = activePolicy;
        this.vatMultiplier = vatMultiplier;
    }

    public Money quote(Room room, DateRange stay,
                       MembershipLevel membership,
                       Set<ExtraService> extras) {

        PriceCalculator calculator =
                new RoomPriceCalculator(room, stay);

        for (ExtraService extra : extras) {
            calculator = extra.decorate(calculator, stay);
        }

        Money subtotal = calculator.subtotal();

        PricingContext context =
                new PricingContext(stay, membership);

        Money total =
                activePolicy.applyAdjustments(subtotal, context);

        return total.times(vatMultiplier).roundedHalfUp();
    }

    public void switchPolicy(PricingPolicy policy) {
        this.activePolicy = policy;
    }

    public String activePolicyName() {
        return activePolicy.name();
    }
}