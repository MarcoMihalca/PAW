package ro.paw.cycling.controller;

import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;
import ro.paw.cycling.service.LiveFeedSseService;

/**
 * Endpoint HTTP pentru Server-Sent Events (Content-Type: text/event-stream).
 */
@RestController
@RequestMapping("/sse")
public class LiveFeedSseController {

    private final LiveFeedSseService liveFeedSseService;

    public LiveFeedSseController(LiveFeedSseService liveFeedSseService) {
        this.liveFeedSseService = liveFeedSseService;
    }

    @GetMapping(value = "/feed", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public SseEmitter streamLiveFeed() {
        return liveFeedSseService.subscribe();
    }
}
