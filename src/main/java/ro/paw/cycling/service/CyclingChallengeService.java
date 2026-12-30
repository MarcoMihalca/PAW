package ro.paw.cycling.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import ro.paw.cycling.domain.entity.ChallengeEntry;
import ro.paw.cycling.domain.entity.CyclingChallenge;
import ro.paw.cycling.domain.entity.User;
import ro.paw.cycling.domain.enums.ChallengeStatus;
import ro.paw.cycling.domain.enums.DifficultyLevel;
import ro.paw.cycling.dto.ChallengeEntryDto;
import ro.paw.cycling.dto.CommunityStatsDto;
import ro.paw.cycling.dto.CyclingChallengeDto;
import ro.paw.cycling.dto.LiveFeedEventDto;
import ro.paw.cycling.repository.ChallengeEntryRepository;
import ro.paw.cycling.repository.CyclingChallengeRepository;
import ro.paw.cycling.repository.UserRepository;
import ro.paw.cycling.security.CurrentUserProvider;
import ro.paw.cycling.web.form.CreateChallengeForm;
import ro.paw.cycling.web.form.CreateEntryForm;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class CyclingChallengeService {

    private final CyclingChallengeRepository challengeRepository;
    private final ChallengeEntryRepository entryRepository;
    private final UserRepository userRepository;
    private final LiveFeedPublisher liveFeedPublisher;
    private final CommunityStatsService communityStatsService;
    private final CurrentUserProvider currentUserProvider;
    private final Clock clock;

    // Constructor-based Dependency Injection
    public CyclingChallengeService(
            CyclingChallengeRepository challengeRepository,
            ChallengeEntryRepository entryRepository,
            UserRepository userRepository,
            LiveFeedPublisher liveFeedPublisher,
            CommunityStatsService communityStatsService,
            CurrentUserProvider currentUserProvider,
            Clock clock
    ) {
        this.challengeRepository = challengeRepository;
        this.entryRepository = entryRepository;
        this.userRepository = userRepository;
        this.liveFeedPublisher = liveFeedPublisher;
        this.communityStatsService = communityStatsService;
        this.currentUserProvider = currentUserProvider;
        this.clock = clock;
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
        } else {
            challenges = challengeRepository.findAll();
        }

        LocalDateTime now = LocalDateTime.now(clock);
        return challenges.stream()
                .filter(c -> difficulty == null || c.getDifficulty() == difficulty)
                .map(c -> CyclingChallengeDto.fromEntity(c, now))
                .filter(dto -> status == null || dto.status() == status)
                .toList();
    }

    /**
     * PUBLIC: Returneaza provocari paginate, sortate si filtrate (pentru UI si API REST).
     */
    public Page<CyclingChallengeDto> getChallengesPage(
            String search,
            DifficultyLevel difficulty,
            ChallengeStatus status,
            String sort,
            Pageable pageable
    ) {
        List<CyclingChallengeDto> sorted = getChallenges(search, difficulty, status).stream()
                .sorted(challengeComparator(sort))
                .toList();

        int total = sorted.size();
        int pageSize = Math.max(1, Math.min(pageable.getPageSize(), 50));
        int pageNumber = Math.max(0, pageable.getPageNumber());
        int start = Math.min(pageNumber * pageSize, total);
        int end = Math.min(start + pageSize, total);

        return new PageImpl<>(sorted.subList(start, end), pageable, total);
    }

    private Comparator<CyclingChallengeDto> challengeComparator(String sort) {
        String key = sort != null ? sort : "expiresAsc";
        return switch (key) {
            case "expiresDesc" -> Comparator.comparing(
                    CyclingChallengeDto::expiresAt,
                    Comparator.nullsLast(Comparator.reverseOrder())
            );
            case "kmDesc" -> Comparator.comparing(
                    c -> c.currentTotalKm() != null ? c.currentTotalKm() : BigDecimal.ZERO,
                    Comparator.reverseOrder()
            );
            case "distanceDesc" -> Comparator.comparing(
                    c -> c.routeDistanceKm() != null ? c.routeDistanceKm() : BigDecimal.ZERO,
                    Comparator.reverseOrder()
            );
            case "titleAsc" -> Comparator.comparing(
                    CyclingChallengeDto::title,
                    Comparator.nullsLast(String.CASE_INSENSITIVE_ORDER)
            );
            default -> Comparator.comparing(
                    CyclingChallengeDto::expiresAt,
                    Comparator.nullsLast(Comparator.naturalOrder())
            );
        };
    }

    public CyclingChallengeDto getChallengeById(Long id) {
        LocalDateTime now = LocalDateTime.now(clock);
        return challengeRepository.findById(id)
                .map(c -> CyclingChallengeDto.fromEntity(c, now))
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
     */
    @Transactional
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    public ChallengeEntryDto addEntryToChallenge(Long challengeId, CreateEntryForm request) {
        CyclingChallenge challenge = challengeRepository.findById(challengeId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Provocarea de ciclism cu id=" + challengeId + " nu exista."
                ));

        LocalDateTime now = LocalDateTime.now(clock);
        if (!challenge.isActiveAt(now)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Aceasta provocare a expirat sau nu mai este activa."
            );
        }

        User currentUser = getAuthenticatedUser("Utilizatorul autentificat nu a fost gasit in baza de date.");

        ChallengeEntry entry = new ChallengeEntry();
        entry.setChallenge(challenge);
        entry.setUser(currentUser);
        entry.setLoggedKm(request.getLoggedKm());
        entry.setAvgSpeedKmh(request.getAvgSpeedKmh());
        entry.setComment(request.getComment());

        ChallengeEntry savedEntry = entryRepository.save(entry);

        // Actualizam kilometrii totali colectati si numarul de participari pe provocare
        challenge.recordEntry(request.getLoggedKm());
        challengeRepository.save(challenge);

        ChallengeEntryDto result = ChallengeEntryDto.fromEntity(savedEntry);

        liveFeedPublisher.publish("entry-added", buildLiveEvent(
                "ENTRY_ADDED",
                "Tură nouă: " + challenge.getTitle(),
                currentUser.getFirstName() + " " + currentUser.getLastName()
                        + " a înregistrat " + request.getLoggedKm() + " km (total: "
                        + challenge.getCurrentTotalKm() + " km).",
                challenge.getId()
        ));

        return result;
    }

    /**
     * DOAR ADMIN: Creeaza o provocare noua de ciclism.
     */
    @Transactional
    @PreAuthorize("hasRole('ADMIN')")
    public CyclingChallengeDto createChallenge(CreateChallengeForm request) {
        User adminUser = getAuthenticatedUser("Utilizatorul admin nu a fost gasit.");
        LocalDateTime now = LocalDateTime.now(clock);

        CyclingChallenge challenge = new CyclingChallenge();
        challenge.setTitle(request.getTitle().trim());
        challenge.setDescription(request.getDescription().trim());
        challenge.setLocation(request.getLocation().trim());
        challenge.setDifficulty(request.getDifficulty());
        challenge.setRouteDistanceKm(request.getRouteDistanceKm());
        challenge.setElevationGainM(request.getElevationGainM());
        challenge.setTargetTotalKm(request.getTargetTotalKm());
        challenge.setCurrentTotalKm(BigDecimal.ZERO);
        challenge.setParticipantsCount(0);
        challenge.setExpiresAt(request.getExpiresAt() != null
                ? request.getExpiresAt()
                : now.plusDays(7));
        challenge.setStatus(ChallengeStatus.ACTIVE);
        challenge.setCreatedBy(adminUser);

        CyclingChallenge saved = challengeRepository.save(challenge);
        CyclingChallengeDto result = CyclingChallengeDto.fromEntity(saved, now);

        liveFeedPublisher.publish("challenge-created", buildLiveEvent(
                "CHALLENGE_CREATED",
                "Provocare nouă: " + saved.getTitle(),
                "Locație: " + saved.getLocation() + " • Dificultate: " + saved.getDifficulty()
                        + " • Traseu: " + saved.getRouteDistanceKm() + " km.",
                saved.getId()
        ));

        return result;
    }

    /**
     * DOAR ADMIN: Sterge o provocare de ciclism.
     */
    @Transactional
    @PreAuthorize("hasRole('ADMIN')")
    public void deleteChallenge(Long id) {
        CyclingChallenge challenge = challengeRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Provocarea de ciclism cu id=" + id + " nu exista."
                ));
        String title = challenge.getTitle();
        challengeRepository.delete(challenge);
        challengeRepository.flush();

        liveFeedPublisher.publish("challenge-deleted", buildLiveEvent(
                "CHALLENGE_DELETED",
                "Provocare ștearsă: " + title,
                "Provocarea #" + id + " a fost eliminată de administrator.",
                null
        ));
    }

    private User getAuthenticatedUser(String notFoundMessage) {
        String currentEmail = currentUserProvider.getCurrentUserEmail()
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, notFoundMessage));
        return userRepository.findByEmailIgnoreCase(currentEmail)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, notFoundMessage));
    }

    private LiveFeedEventDto buildLiveEvent(String type, String title, String message, Long challengeId) {
        CommunityStatsDto stats = communityStatsService.getStats();
        return new LiveFeedEventDto(
                type,
                title,
                message,
                challengeId,
                stats.activeChallengesCount(),
                stats.totalLoggedKm(),
                stats.totalParticipants(),
                LocalDateTime.now(clock)
        );
    }
}
