package ro.paw.cycling.service;

import ro.paw.cycling.dto.LiveFeedEventDto;

/**
 * Abstracție pentru publicarea evenimentelor live din comunitate.
 * Permite decuplarea serviciilor de domeniu de mecanismul de transport (SSE, WebSocket etc.) (DIP & OCP).
 */
public interface LiveFeedPublisher {

    void publish(String eventName, LiveFeedEventDto payload);
}
