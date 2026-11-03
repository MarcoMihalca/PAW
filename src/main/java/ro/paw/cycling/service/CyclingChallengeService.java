package ro.paw.cycling.service;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import ro.paw.cycling.domain.entity.CyclingChallenge;
import ro.paw.cycling.domain.enums.ChallengeStatus;
import ro.paw.cycling.domain.enums.DifficultyLevel;
import ro.paw.cycling.dto.ChallengeEntryDto;
import ro.paw.cycling.dto.CyclingChallengeDto;
import ro.paw.cycling.repository.ChallengeEntryRepository;
import ro.paw.cycling.repository.CyclingChallengeRepository;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class CyclingChallengeService {

    private final CyclingChallengeRepository challengeRepository;
    private final ChallengeEntryRepository entryRepository;

    // Constructor-based Dependency Injection
    public CyclingChallengeService(
            CyclingChallengeRepository challengeRepository,
            ChallengeEntryRepository entryRepository
    ) {
        this.challengeRepository = challengeRepository;
        this.entryRepository = entryRepository;
    }

    /**
     * Returneaza lista de trasee/provocari cu posibilitate de cautare (dupa titlu sau locatie)
     * si filtrare dupa dificultate sau status.
     */
    public List<CyclingChallengeDto> getChallenges(
            String search,
            DifficultyLevel difficulty,
            ChallengeStatus status
    ) {
        List<CyclingChallenge> challenges;

        if (search != null && !search.isBlank()) {
            String trimmed = search.trim();
            challenges = challengeRepository.findByTitleContainingIgnoreCaseOrLocationContainingIgnoreCase(
                    trimmed, trimmed
            );
        } else if (difficulty != null) {
            challenges = challengeRepository.findByDifficultyOrderByExpiresAtAsc(difficulty);
        } else if (status != null) {
            challenges = challengeRepository.findByStatusOrderByExpiresAtAsc(status);
        } else {
            challenges = challengeRepository.findAll();
        }

        // Aplicam filtrele aditionale daca au fost combinate in query string
        return challenges.stream()
                .filter(c -> difficulty == null || c.getDifficulty() == difficulty)
                .filter(c -> status == null || c.getStatus() == status)
                .map(CyclingChallengeDto::fromEntity)
                .toList();
    }

    public CyclingChallengeDto getChallengeById(Long id) {
        return challengeRepository.findById(id)
                .map(CyclingChallengeDto::fromEntity)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Provocarea de ciclism cu id=" + id + " nu a fost gasita."
                ));
    }

    public List<ChallengeEntryDto> getEntriesForChallenge(Long challengeId) {
        if (!challengeRepository.existsById(challengeId)) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Provocarea de ciclism cu id=" + challengeId + " nu exista."
            );
        }

        return entryRepository.findByChallengeIdOrderByCreatedAtDesc(challengeId)
                .stream()
                .map(ChallengeEntryDto::fromEntity)
                .toList();
    }
}
