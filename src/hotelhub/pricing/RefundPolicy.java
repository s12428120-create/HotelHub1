package hotelhub.pricing;

import hotelhub.model.guest.MembershipLevel;
import hotelhub.model.value.Money;

public interface RefundPolicy {

    Money refundFor(Money paid, long daysBeforeCheckIn, MembershipLevel membership);
}