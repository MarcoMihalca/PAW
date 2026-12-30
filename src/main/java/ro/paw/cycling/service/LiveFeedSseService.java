package ro.paw.cycling.service;

import org.springframework.stereotype.Service;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;
import ro.paw.cycling.dto.LiveFeedEventDto;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Serviciu Server-Sent Events (SSE) care gestioneaza conexiunile active
 * si trimite notificari in timp real (server -> browser) peste HTTP.
 */
@Service
public class LiveFeedSseService implements LiveFeedPublisher {

    private final List<SseEmitter> emitters = new CopyOnWriteArrayList<>();
    private final Clock clock;

    public LiveFeedSseService(Clock clock) {
        this.clock = clock;
    }

    public SseEmitter subscribe() {
        // Timeout 0 = conexiunea ramane deschisa pana cand clientul inchide pagina
        SseEmitter emitter = new SseEmitter(0L);
        emitters.add(emitter);

        Runnable cleanup = () -> emitters.remove(emitter);
        emitter.onCompletion(cleanup);
        emitter.onTimeout(cleanup);
        emitter.onError(ex -> cleanup.run());

        try {
            LiveFeedEventDto welcome = new LiveFeedEventDto(
                    "CONNECTED",
                    "Conexiune SSE activă",
                    "Asculți evenimentele live din comunitatea VeloApp.",
                    null,
                    null,
                    null,
                    null,
                    LocalDateTime.now(clock)
            );
            emitter.send(SseEmitter.event().name("connected").data(welcome));
        } catch (Exception ex) {
            emitters.remove(emitter);
        }

        return emitter;
    }

    @Override
    public void publish(String eventName, LiveFeedEventDto payload) {
        for (SseEmitter emitter : emitters) {
            try {
                emitter.send(SseEmitter.event().name(eventName).data(payload));
            } catch (Exception ex) {
                emitters.remove(emitter);
            }
        }
    }

    public int getActiveSubscribersCount() {
        return emitters.size();
    }
}
