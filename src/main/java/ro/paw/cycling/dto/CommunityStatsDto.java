package ro.paw.cycling.dto;

import java.math.BigDecimal;

/**
 * Statistici agregate ale comunității (folosite pe pagina principală și în feed-ul live SSE).
 */
public record CommunityStatsDto(
        long activeChallengesCount,
        long totalChallengesCount,
        BigDecimal totalLoggedKm,
        int totalParticipants
) {
}
