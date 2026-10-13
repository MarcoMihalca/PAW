package ro.ubm.paw.lab1.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import ro.ubm.paw.lab1.notificari.NotificationService;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.Map;

@Service
public class OrderService {

    private final Map<String, NotificationService> notificatori;
    private final Clock clock;
    private final String sablonMesaj;

    public OrderService(Map<String, NotificationService> notificatori,
                        Clock clock,
                        @Value("${app.mesaj.comanda:Comanda primita la %s}") String sablonMesaj) {
        this.notificatori = notificatori;
        this.clock = clock;
        this.sablonMesaj = sablonMesaj;
    }

    public String plaseazaComandaPeCanal(String client, String canal) {
        NotificationService service = notificatori.get(canal.toLowerCase());
        if (service == null) {
            throw new IllegalArgumentException("Canal de notificare necunoscut: " + canal +
                    ". Canale disponibile: " + notificatori.keySet());
        }

        String dataOra = LocalDateTime.now(clock).withNano(0).toString();
        String mesaj = String.format(sablonMesaj, dataOra);
        return service.send(client, mesaj);
    }
}