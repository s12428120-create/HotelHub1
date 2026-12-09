package hotelhub.notification;

import hotelhub.event.BookingEvent;
import hotelhub.event.BookingObserver;
import hotelhub.model.value.Email;

public class EmailNotificationObserver implements BookingObserver {

    private final EmailSender emailSender;

    public EmailNotificationObserver(EmailSender emailSender) {
        this.emailSender = emailSender;
    }

    @Override
    public void onEvent(BookingEvent event) {

        Email recipient = event.booking().guest().email();

        String eventName = event.type()
                .name()
                .replace('_', ' ');

        String subject = "HotelHub - Booking " + eventName;

        String htmlBody =
                "<p>Your booking has been updated.</p>" +
                        "<p>Event: " + eventName + "</p>";

        emailSender.send(recipient, subject, htmlBody);
    }
}
