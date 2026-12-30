package ro.paw.cycling.dto;

import ro.paw.cycling.domain.entity.CyclingChallenge;
import ro.paw.cycling.domain.enums.ChallengeStatus;
import ro.paw.cycling.domain.enums.DifficultyLevel;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;

/**
 * DTO pentru traseele / provocarile de ciclism.
 * Aplatizeaza relatia ManyToOne cu User (createdBy) pentru a evita
 * expunerea entitatii User complete si erorile LazyInitializationException.
 */
public record CyclingChallengeDto(
        Long id,
        String title,
        String description,
        String location,
        DifficultyLevel difficulty,
        BigDecimal routeDistanceKm,
        Integer elevationGainM,
        BigDecimal targetTotalKm,
        BigDecimal currentTotalKm,
        Integer participantsCount,
        LocalDateTime expiresAt,
        ChallengeStatus status,
        String createdByUsername,
        String createdByFullName,
        LocalDateTime createdAt
) {
    public int progressPercent() {
        if (targetTotalKm == null || targetTotalKm.compareTo(BigDecimal.ZERO) <= 0) {
            return 0;
        }
        BigDecimal current = currentTotalKm != null ? currentTotalKm : BigDecimal.ZERO;
        int pct = current.multiply(BigDecimal.valueOf(100))
                .divide(targetTotalKm, 0, RoundingMode.HALF_UP)
                .intValue();
        return Math.min(100, Math.max(0, pct));
    }

    public static CyclingChallengeDto fromEntity(CyclingChallenge challenge, LocalDateTime now) {
        String creatorUsername = challenge.getCreatedBy() != null
                ? challenge.getCreatedBy().getUsername()
                : null;
        String creatorFullName = challenge.getCreatedBy() != null
                ? challenge.getCreatedBy().getFirstName() + " " + challenge.getCreatedBy().getLastName()
                : null;

        return new CyclingChallengeDto(
                challenge.getId(),
                challenge.getTitle(),
                challenge.getDescription(),
                challenge.getLocation(),
                challenge.getDifficulty(),
                challenge.getRouteDistanceKm(),
                challenge.getElevationGainM(),
                challenge.getTargetTotalKm(),
                challenge.getCurrentTotalKm(),
                challenge.getParticipantsCount(),
                challenge.getExpiresAt(),
                challenge.effectiveStatus(now),
                creatorUsername,
                creatorFullName,
                challenge.getCreatedAt()
        );
    }
}
