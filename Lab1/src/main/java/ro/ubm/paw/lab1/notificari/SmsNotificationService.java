package ro.ubm.paw.lab1.notificare;

import org.springframework.stereotype.Service;

@Service("sms") // Numele specific al bean-ului, folosit ulterior cu @Qualifier("sms")
public class SmsNotificationService implements ro.ubm.paw.lab1.notificare.NotificationService {

    @Override
    public String send(String destinatar, String mesaj) {
        return "[SMS] catre " + destinatar + ": " + mesaj;
    }
}