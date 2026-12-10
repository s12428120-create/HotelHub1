package hotelhub.payment;

import hotelhub.exception.PaymentProviderException;
import hotelhub.model.value.Money;

final class RefundValidation {

    private RefundValidation() {
    }

    static Money validate(ProviderId provider, PaymentRecord payment, Money amount) {
        if (payment == null || payment.provider() != provider) {
            throw new PaymentProviderException("Refund requires a payment from " + provider);
        }
        if (amount == null || payment.amount() == null) {
            throw new PaymentProviderException("Refund and original payment amounts are required");
        }

        Money rounded = amount.roundedHalfUp();
        if (!rounded.isPositive()) {
            throw new PaymentProviderException("Rounded refund amount must be positive");
        }
        if (rounded.amount().compareTo(payment.amount().amount()) > 0) {
            throw new PaymentProviderException("Refund exceeds the original payment");
        }
        return rounded;
    }
}
