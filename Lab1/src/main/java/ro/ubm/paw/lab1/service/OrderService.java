package ro.ubm.paw.lab1.service;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import ro.ubm.paw.lab1.notificare.NotificationService;

import java.time.Clock;
import java.time.LocalDateTime;

@Service
public class OrderService {

    // Primește @Primary (EmailNotificationService)
    private final NotificationService notificare;

    // Primește explicit bean-ul "sms"
    private final NotificationService notificareUrgenta;

    // Bean-ul definit în AppConfig
    private final Clock clock;

    // Fiind un singur constructor, Spring face automat injecția (fără @Autowired)
    public OrderService(NotificationService notificare,
                        @Qualifier("sms") NotificationService notificareUrgenta,
                        Clock clock) {
        this.notificare = notificare;
        this.notificareUrgenta = notificareUrgenta;
        this.clock = clock;
    }

    public String plaseazaComanda(String client, boolean urgenta) {
        String mesaj = "Comanda primita la " + LocalDateTime.now(clock).withNano(0);
        return urgenta ? notificareUrgenta.send(client, mesaj)
                : notificare.send(client, mesaj);
    }
}