package hotelhub.pricing;

import hotelhub.model.guest.MembershipLevel;
import hotelhub.model.value.DateRange;

import java.time.LocalDate;

public final class PricingContext {

    private final LocalDate checkIn;
    private final int nights;
    private final MembershipLevel membership;

    public PricingContext(DateRange stay, MembershipLevel membership) {

        this.checkIn = stay.checkIn();
        this.nights = stay.nights();
        this.membership = membership;
    }

    public LocalDate checkIn() {
        return checkIn;
    }

    public int nights() {
        return nights;
    }

    public MembershipLevel membership() {
        return membership;
    }
}