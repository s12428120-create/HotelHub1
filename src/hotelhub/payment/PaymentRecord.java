
package hotelhub.payment;

import hotelhub.model.value.Money;

public final class PaymentRecord {

    private final ProviderId provider;
    private final String transactionRef;
    private final Money amount;

    public PaymentRecord(ProviderId provider,
                         String transactionRef,
                         Money amount) {

        this.provider = provider;
        this.transactionRef = transactionRef;
        this.amount = amount;
    }

    public ProviderId provider() {
        return provider;
    }

    public String transactionRef() {
        return transactionRef;
    }

    public Money amount() {
        return amount;
    }
}
