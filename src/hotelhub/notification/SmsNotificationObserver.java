package hotelhub.notification;

import hotelhub.event.BookingEvent;
import hotelhub.event.BookingObserver;
import hotelhub.model.value.PhoneNumber;

public class SmsNotificationObserver implements BookingObserver {

    private final SmsSender smsSender;

    public SmsNotificationObserver(SmsSender smsSender) {
        this.smsSender = smsSender;
    }

    @Override
    public void onEvent(BookingEvent event) {

        event.booking().guest().phone().ifPresent(phone -> {

            String eventName = event.type()
                    .name()
                    .replace('_', ' ');

            String message =
                    "HotelHub: Your booking status is " + eventName;

            smsSender.send(phone, message);
        });
    }
}
