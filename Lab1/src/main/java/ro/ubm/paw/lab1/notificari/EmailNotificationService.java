package ro.ubm.paw.lab1.notificari;

import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Service;

@Service
//@Primary // Implementarea aleasă implicit când există mai multe beans de acest tip
public class EmailNotificationService implements ro.ubm.paw.lab1.notificare.NotificationService {

    @Override
    public String send(String destinatar, String mesaj) {
        return "[EMAIL] catre " + destinatar + ": " + mesaj;
    }
}