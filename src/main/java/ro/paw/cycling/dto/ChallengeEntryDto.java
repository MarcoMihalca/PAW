package ro.paw.cycling.dto;

import ro.paw.cycling.domain.entity.ChallengeEntry;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * DTO pentru o contributie (kilometri parcursi) inregistrata de un ciclist la o provocare.
 */
public record ChallengeEntryDto(
        Long id,
        Long challengeId,
        Long userId,
        String username,
        String riderFullName,
        BigDecimal loggedKm,
        BigDecimal avgSpeedKmh,
        String comment,
        LocalDateTime createdAt
) {
    public static ChallengeEntryDto fromEntity(ChallengeEntry entry) {
        String riderName = entry.getUser() != null
                ? entry.getUser().getFirstName() + " " + entry.getUser().getLastName()
                : null;

        return new ChallengeEntryDto(
                entry.getId(),
                entry.getChallenge().getId(),
                entry.getUser().getId(),
                entry.getUser().getUsername(),
                riderName,
                entry.getLoggedKm(),
                entry.getAvgSpeedKmh(),
                entry.getComment(),
                entry.getCreatedAt()
        );
    }
}
