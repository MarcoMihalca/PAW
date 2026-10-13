package ro.ubm.paw.lab1.notificari;

import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Service;

@Service("email")
@Primary
public class EmailNotificationService implements NotificationService {

    @Override
    public String send(String destinatar, String mesaj) {
        return "[EMAIL] catre " + destinatar + ": " + mesaj;
    }
}