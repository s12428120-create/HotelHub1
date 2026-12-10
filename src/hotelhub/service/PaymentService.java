package hotelhub.service;

import hotelhub.model.booking.Booking;
import hotelhub.model.value.Money;
import hotelhub.payment.PaymentGatewayRegistry;
import hotelhub.payment.PaymentRecord;
import hotelhub.payment.ProviderId;
import hotelhub.payment.RefundRecord;

public class PaymentService {

    private final PaymentGatewayRegistry registry;
    private ProviderId selectedProvider;

    public PaymentService(
            PaymentGatewayRegistry registry,
            ProviderId selectedProvider) {

        this.registry = registry;
        this.selectedProvider = selectedProvider;
    }

    public PaymentRecord charge(Booking booking) {

        return registry.gatewayFor(selectedProvider)
                .charge(
                        booking.id(),
                        booking.quotedTotal()
                );
    }

    public RefundRecord refund(
            PaymentRecord payment,
            Money amount) {

        return registry.gatewayFor(payment.provider())
                .refund(payment, amount);
    }

    public void switchProvider(ProviderId provider) {

        registry.gatewayFor(provider);
        this.selectedProvider = provider;
    }

    public ProviderId selectedProvider() {
        return selectedProvider;
    }
}