package ro.paw.cycling.service;

import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import ro.paw.cycling.domain.entity.ChallengeEntry;
import ro.paw.cycling.domain.entity.CyclingChallenge;
import ro.paw.cycling.domain.entity.User;
import ro.paw.cycling.domain.enums.ChallengeStatus;
import ro.paw.cycling.domain.enums.DifficultyLevel;
import ro.paw.cycling.dto.ChallengeEntryDto;
import ro.paw.cycling.dto.CreateChallengeRequestDto;
import ro.paw.cycling.dto.CreateEntryRequestDto;
import ro.paw.cycling.dto.CyclingChallengeDto;
import ro.paw.cycling.dto.LiveFeedEventDto;
import ro.paw.cycling.repository.ChallengeEntryRepository;
import ro.paw.cycling.repository.CyclingChallengeRepository;
import ro.paw.cycling.repository.UserRepository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class CyclingChallengeService {

    private final CyclingChallengeRepository challengeRepository;
    private final ChallengeEntryRepository entryRepository;
    private final UserRepository userRepository;
    private final LiveFeedSseService liveFeedSseService;

    // Constructor-based Dependency Injection
    public CyclingChallengeService(
            CyclingChallengeRepository challengeRepository,
            ChallengeEntryRepository entryRepository,
            UserRepository userRepository,
            LiveFeedSseService liveFeedSseService
    ) {
        this.challengeRepository = challengeRepository;
        this.entryRepository = entryRepository;
        this.userRepository = userRepository;
        this.liveFeedSseService = liveFeedSseService;
    }

    /**
     * PUBLIC: Returneaza lista de trasee/provocari cu posibilitate de cautare si filtrare.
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

    /**
     * DOAR UTILIZATORI LOGATI (USER sau ADMIN): Returneaza turele inregistrate la o provocare.
     */
    @PreAuthorize("isAuthenticated()")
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

    /**
     * DOAR UTILIZATORI LOGATI (USER sau ADMIN): Adauga o tura / kilometri la o provocare activa.
     * Identifica automat utilizatorul curent din SecurityContext (token-ul JWT).
     */
    @Transactional
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    public ChallengeEntryDto addEntryToChallenge(Long challengeId, CreateEntryRequestDto request) {
        CyclingChallenge challenge = challengeRepository.findById(challengeId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Provocarea de ciclism cu id=" + challengeId + " nu exista."
                ));

        if (challenge.getStatus() != ChallengeStatus.ACTIVE || challenge.getExpiresAt().isBefore(LocalDateTime.now())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Aceasta provocare a expirat sau nu mai este activa."
            );
        }

        String currentEmail = SecurityContextHolder.getContext().getAuthentication().getName();
        User currentUser = userRepository.findByEmailIgnoreCase(currentEmail)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED,
                        "Utilizatorul autentificat nu a fost gasit in baza de date."
                ));

        ChallengeEntry entry = new ChallengeEntry();
        entry.setChallenge(challenge);
        entry.setUser(currentUser);
        entry.setLoggedKm(request.loggedKm());
        entry.setAvgSpeedKmh(request.avgSpeedKmh());
        entry.setComment(request.comment());

        ChallengeEntry savedEntry = entryRepository.save(entry);

        // Actualizam kilometrii totali colectati si numarul de participari pe provocare
        challenge.setCurrentTotalKm(challenge.getCurrentTotalKm().add(request.loggedKm()));
        challenge.setParticipantsCount(challenge.getParticipantsCount() + 1);
        challengeRepository.save(challenge);

        ChallengeEntryDto result = ChallengeEntryDto.fromEntity(savedEntry);

        liveFeedSseService.broadcast("entry-added", new LiveFeedEventDto(
                "ENTRY_ADDED",
                "Tură nouă: " + challenge.getTitle(),
                currentUser.getFirstName() + " " + currentUser.getLastName()
                        + " a înregistrat " + request.loggedKm() + " km (total: "
                        + challenge.getCurrentTotalKm() + " km).",
                challenge.getId(),
                LocalDateTime.now()
        ));

        return result;
    }

    /**
     * DOAR ADMIN: Creeaza o provocare noua de ciclism.
     */
    @Transactional
    @PreAuthorize("hasRole('ADMIN')")
    public CyclingChallengeDto createChallenge(CreateChallengeRequestDto request) {
        String currentEmail = SecurityContextHolder.getContext().getAuthentication().getName();
        User adminUser = userRepository.findByEmailIgnoreCase(currentEmail)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED,
                        "Utilizatorul admin nu a fost gasit."
                ));

        CyclingChallenge challenge = new CyclingChallenge();
        challenge.setTitle(request.title().trim());
        challenge.setDescription(request.description().trim());
        challenge.setLocation(request.location().trim());
        challenge.setDifficulty(request.difficulty());
        challenge.setRouteDistanceKm(request.routeDistanceKm());
        challenge.setElevationGainM(request.elevationGainM());
        challenge.setTargetTotalKm(request.targetTotalKm());
        challenge.setCurrentTotalKm(BigDecimal.ZERO);
        challenge.setParticipantsCount(0);
        challenge.setExpiresAt(request.expiresAt() != null
                ? request.expiresAt()
                : LocalDateTime.now().plusDays(7));
        challenge.setStatus(ChallengeStatus.ACTIVE);
        challenge.setCreatedBy(adminUser);

        CyclingChallenge saved = challengeRepository.save(challenge);
        CyclingChallengeDto result = CyclingChallengeDto.fromEntity(saved);

        liveFeedSseService.broadcast("challenge-created", new LiveFeedEventDto(
                "CHALLENGE_CREATED",
                "Provocare nouă: " + saved.getTitle(),
                "Locație: " + saved.getLocation() + " • Dificultate: " + saved.getDifficulty()
                        + " • Traseu: " + saved.getRouteDistanceKm() + " km.",
                saved.getId(),
                LocalDateTime.now()
        ));

        return result;
    }

    /**
     * DOAR ADMIN: Sterge o provocare de ciclism.
     */
    @Transactional
    @PreAuthorize("hasRole('ADMIN')")
    public void deleteChallenge(Long id) {
        if (!challengeRepository.existsById(id)) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Provocarea de ciclism cu id=" + id + " nu exista."
            );
        }
        challengeRepository.deleteById(id);
    }
}
