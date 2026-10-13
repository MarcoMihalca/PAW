package ro.ubm.paw.lab1.notificari;

import org.springframework.stereotype.Service;

@Service("push")
public class PushNotificationService implements NotificationService {

    @Override
    public String send(String destinatar, String mesaj) {
        return "[PUSH] catre " + destinatar + ": " + mesaj;
    }
}