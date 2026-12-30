package ro.paw.cycling.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ro.paw.cycling.domain.entity.CyclingChallenge;
import ro.paw.cycling.dto.CommunityStatsDto;
import ro.paw.cycling.repository.CyclingChallengeRepository;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Serviciu dedicat calculului statisticilor agregate ale comunității (SRP).
 */
@Service
@Transactional(readOnly = true)
public class CommunityStatsService {

    private final CyclingChallengeRepository challengeRepository;
    private final Clock clock;

    public CommunityStatsService(CyclingChallengeRepository challengeRepository, Clock clock) {
        this.challengeRepository = challengeRepository;
        this.clock = clock;
    }

    public CommunityStatsDto getStats() {
        List<CyclingChallenge> all = challengeRepository.findAll();
        LocalDateTime now = LocalDateTime.now(clock);

        long activeCount = all.stream()
                .filter(c -> c.isActiveAt(now))
                .count();

        BigDecimal totalKm = all.stream()
                .map(c -> c.getCurrentTotalKm() != null ? c.getCurrentTotalKm() : BigDecimal.ZERO)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        int totalParticipants = all.stream()
                .mapToInt(c -> c.getParticipantsCount() != null ? c.getParticipantsCount() : 0)
                .sum();

        return new CommunityStatsDto(activeCount, all.size(), totalKm, totalParticipants);
    }
}
