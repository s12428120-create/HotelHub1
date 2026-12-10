package hotelhub.notification;

import hotelhub.model.value.PhoneNumber;

public interface SmsSender {

    void send(PhoneNumber to, String text);

}
