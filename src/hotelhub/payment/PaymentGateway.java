
package hotelhub.payment;

import hotelhub.model.value.BookingId;
import hotelhub.model.value.Money;

public interface PaymentGateway {

    ProviderId provider();

    PaymentRecord charge(BookingId bookingId, Money amount);

    RefundRecord refund(PaymentRecord payment, Money amount);
}
