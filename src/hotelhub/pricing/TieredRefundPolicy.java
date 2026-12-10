package hotelhub.pricing;

import hotelhub.model.guest.MembershipLevel;
import hotelhub.model.value.Money;

import java.math.BigDecimal;

public class TieredRefundPolicy implements RefundPolicy {

    private final int fullRefundMinDays;
    private final int partialRefundMinDays;

    public TieredRefundPolicy(int fullRefundMinDays, int partialRefundMinDays) {

        this.fullRefundMinDays = fullRefundMinDays;
        this.partialRefundMinDays = partialRefundMinDays;
    }

    @Override
    public Money refundFor(Money paid, long daysBeforeCheckIn, MembershipLevel membership) {

        if (membership.grantsFullRefund()) {
            return paid.roundedHalfUp();
        }

        if (daysBeforeCheckIn >= fullRefundMinDays) {
            return paid.roundedHalfUp();
        }

        if (daysBeforeCheckIn >= partialRefundMinDays) {
            return paid.times(new BigDecimal("0.50")).roundedHalfUp();
        }

        return Money.zero().roundedHalfUp();
    }
}