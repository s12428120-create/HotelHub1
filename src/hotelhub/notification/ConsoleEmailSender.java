package hotelhub.notification;

import hotelhub.model.value.Email;

public class ConsoleEmailSender implements EmailSender {

    @Override
    public void send(Email to, String subject, String htmlBody) {

        System.out.println("========== EMAIL ==========");
        System.out.println("To: " + to);
        System.out.println("Subject: " + subject);
        System.out.println("Message: " + htmlBody);
        System.out.println("===========================");

    }
}