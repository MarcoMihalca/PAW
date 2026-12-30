package ro.paw.cycling.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Payload JSON trimis prin Server-Sent Events (SSE) catre clientii conectati.
 */
public record LiveFeedEventDto(
        String type,
        String title,
        String message,
        Long challengeId,
        Long activeChallengesCount,
        BigDecimal totalLoggedKm,
        Integer totalParticipants,
        LocalDateTime timestamp
) {
}
