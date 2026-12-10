package hotelhub.notification;

import hotelhub.model.value.PhoneNumber;

public class ConsoleSmsSender implements SmsSender {

    @Override
    public void send(PhoneNumber to, String text) {

        System.out.println("========== SMS ==========");
        System.out.println("To: " + to);
        System.out.println("Message: " + text);
        System.out.println("=========================");

    }
}
