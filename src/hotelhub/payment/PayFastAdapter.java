package hotelhub.payment;

import com.thirdparty.PayFastClient;
import hotelhub.exception.PaymentDeclinedException;
import hotelhub.exception.PaymentProviderException;
import hotelhub.model.value.BookingId;
import hotelhub.model.value.Money;

import java.util.UUID;

public class PayFastAdapter implements PaymentGateway {

    private final PayFastClient client;
    private final String merchantKey;
    private final String currencyIso;

    public PayFastAdapter(PayFastClient client, String merchantKey, String currencyIso) {
        this.client = client;
        this.merchantKey = merchantKey;
        this.currencyIso = currencyIso;
    }

    @Override
    public ProviderId provider() {
        return ProviderId.PAYFAST;
    }

    @Override
    public PaymentRecord charge(BookingId bookingId, Money amount) {
        Money rounded = amount.roundedHalfUp();
        long cents;
        try {
            cents = rounded.toCents();
        } catch (ArithmeticException e) {
            throw new PaymentDeclinedException("Amount exceeds PayFast's supported range");
        }
        int code = client.makeTxn(merchantKey, cents, currencyIso);
        if (code == 402 || code == 451) {
            throw new PaymentDeclinedException("PayFast declined payment with code " + code);
        }
        if (code != 0) {
            throw new PaymentProviderException("PayFast payment failed with code " + code);
        }
        return new PaymentRecord(provider(), "PF-" + UUID.randomUUID(), rounded);
    }

    @Override
    public RefundRecord refund(PaymentRecord payment, Money amount) {
        Money rounded = RefundValidation.validate(provider(), payment, amount);
        int code = client.reverseTxn(merchantKey, rounded.toCents());
        if (code != 0) {
            throw new PaymentProviderException("PayFast refund failed with code " + code);
        }
        return new RefundRecord(payment.transactionRef(), rounded);
    }
}
