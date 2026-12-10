
package hotelhub.payment;

import hotelhub.exception.PaymentProviderException;

import java.util.HashMap;
import java.util.Map;

public class PaymentGatewayRegistry {

    private final Map<ProviderId, PaymentGateway> gateways =
            new HashMap<>();

    public void register(PaymentGateway gateway) {
        gateways.put(gateway.provider(), gateway);
    }

    public PaymentGateway gatewayFor(ProviderId provider) {

        PaymentGateway gateway = gateways.get(provider);

        if (gateway == null) {
            throw new PaymentProviderException(
                    "Unknown payment provider: " + provider
            );
        }

        return gateway;
    }
}
