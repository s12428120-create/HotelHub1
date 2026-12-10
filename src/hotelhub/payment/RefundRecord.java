
package hotelhub.payment;

import hotelhub.model.value.Money;

public final class RefundRecord {

    private final String providerRef;
    private final Money amount;

    public RefundRecord(String providerRef, Money amount) {
        this.providerRef = providerRef;
        this.amount = amount;
    }

    public Money amount() {
        return amount;
    }
}
