package hotelhub.model.guest;

import java.math.BigDecimal;

public enum MembershipLevel {

    REGULAR("1.00", false),
    SILVER("0.95", false),
    GOLD("0.90", true);

    private final BigDecimal discount;
    private final boolean fullRefundGuarantee;

    MembershipLevel(String discount,
                    boolean fullRefundGuarantee) {

        this.discount = new BigDecimal(discount);
        this.fullRefundGuarantee = fullRefundGuarantee;
    }

    public BigDecimal discountFactor() {
        return discount;
    }

    public boolean grantsFullRefund() {
        return fullRefundGuarantee;
    }
}