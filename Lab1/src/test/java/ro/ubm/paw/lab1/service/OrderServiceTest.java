package ro.ubm.paw.lab1.service;

import org.junit.jupiter.api.Test;
import ro.ubm.paw.lab1.notificari.NotificationService;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneId;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;

class OrderServiceTest {

    @Test
    void testPlaseazaComandaFaraSpring() {
        // 1. Clock fixat la un moment exact în timp
        Instant instantFix = Instant.parse("2026-10-13T10:00:00Z");
        ZoneId zoneId = ZoneId.of("UTC");
        Clock clockFix = Clock.fixed(instantFix, zoneId);

        // 2. NotificationService simulat cu o expresie lambda
        NotificationService mockEmail = (destinatar, mesaj) -> "[TEST] " + destinatar + ": " + mesaj;

        // 3. Instanțiere directă cu new
        Map<String, NotificationService> map = Map.of("email", mockEmail);
        String sablon = "Comanda la %s";
        OrderService orderService = new OrderService(map, clockFix, sablon);

        // 4. Execuție și verificare rezultat exact
        String rezultat = orderService.plaseazaComandaPeCanal("Ion", "email");
        assertEquals("[TEST] Ion: Comanda la 2026-10-13T10:00", rezultat);
    }
}
