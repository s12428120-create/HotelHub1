
package hotelhub.payment;

import com.thirdparty.GlobalPayGateway;
import com.thirdparty.GlobalPayGateway.GlobalPayException;
import hotelhub.exception.PaymentDeclinedException;
import hotelhub.exception.PaymentProviderException;
import hotelhub.model.value.BookingId;
import hotelhub.model.value.Money;

public class GlobalPayAdapter implements PaymentGateway {

    private final GlobalPayGateway gateway;
    private final String apiToken;
    private final String currencyIso;

    public GlobalPayAdapter(GlobalPayGateway gateway,
                            String apiToken,
                            String currencyIso) {

        this.gateway = gateway;
        this.apiToken = apiToken;
        this.currencyIso = currencyIso;
    }

    @Override
    public ProviderId provider() {
        return ProviderId.GLOBALPAY;
    }

    @Override
    public PaymentRecord charge(BookingId bookingId, Money amount) {

        Money roundedAmount = amount.roundedHalfUp();

        try {
            String transactionRef = gateway.charge(
                    apiToken,
                    roundedAmount.amount(),
                    currencyIso,
                    bookingId.toString()
            );

            return new PaymentRecord(
                    provider(),
                    transactionRef,
                    roundedAmount
            );

        } catch (GlobalPayException e) {

            if (e.getMessage() != null &&
                    e.getMessage().startsWith("DECLINED")) {

                throw new PaymentDeclinedException(
                        e.getMessage()
                );
            }

            throw new PaymentProviderException(
                    e.getMessage()
            );
        }
    }

    @Override
    public RefundRecord refund(PaymentRecord payment, Money amount) {

        Money roundedAmount = RefundValidation.validate(provider(), payment, amount);

        try {
            gateway.refund(
                    apiToken,
                    payment.transactionRef(),
                    roundedAmount.amount()
            );

            return new RefundRecord(
                    payment.transactionRef(),
                    roundedAmount
            );

        } catch (GlobalPayException e) {

            throw new PaymentProviderException(
                    e.getMessage()
            );
        }
    }
}
