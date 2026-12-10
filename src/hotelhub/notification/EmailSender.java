package hotelhub.notification;

import hotelhub.model.value.Email;

public interface EmailSender {

    void send(Email to, String subject, String htmlBody);

}
