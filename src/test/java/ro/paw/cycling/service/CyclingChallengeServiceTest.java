package ro.paw.cycling.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.web.server.ResponseStatusException;
import ro.paw.cycling.domain.entity.ChallengeEntry;
import ro.paw.cycling.domain.entity.CyclingChallenge;
import ro.paw.cycling.domain.entity.User;
import ro.paw.cycling.domain.enums.ChallengeStatus;
import ro.paw.cycling.domain.enums.DifficultyLevel;
import ro.paw.cycling.dto.CommunityStatsDto;
import ro.paw.cycling.dto.CyclingChallengeDto;
import ro.paw.cycling.dto.LiveFeedEventDto;
import ro.paw.cycling.repository.ChallengeEntryRepository;
import ro.paw.cycling.repository.CyclingChallengeRepository;
import ro.paw.cycling.repository.UserRepository;
import ro.paw.cycling.security.CurrentUserProvider;
import ro.paw.cycling.web.form.CreateEntryForm;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CyclingChallengeServiceTest {

    private static final Clock FIXED_CLOCK =
            Clock.fixed(Instant.parse("2026-06-15T10:00:00Z"), ZoneOffset.UTC);

    @Mock
    private CyclingChallengeRepository challengeRepository;
    @Mock
    private ChallengeEntryRepository entryRepository;
    @Mock
    private UserRepository userRepository;
    @Mock
    private LiveFeedPublisher liveFeedPublisher;
    @Mock
    private CurrentUserProvider currentUserProvider;

    private CommunityStatsService communityStatsService;
    private CyclingChallengeService challengeService;

    @BeforeEach
    void setUp() {
        communityStatsService = new CommunityStatsService(challengeRepository, FIXED_CLOCK);
        challengeService = new CyclingChallengeService(
                challengeRepository,
                entryRepository,
                userRepository,
                liveFeedPublisher,
                communityStatsService,
                currentUserProvider,
                FIXED_CLOCK
        );
    }

    @Test
    void getChallengeByIdMarksPastChallengeAsExpiredUsingInjectedClock() {
        CyclingChallenge challenge = sampleChallenge(1L, LocalDateTime.of(2026, 6, 14, 23, 59));
        when(challengeRepository.findById(1L)).thenReturn(Optional.of(challenge));

        CyclingChallengeDto dto = challengeService.getChallengeById(1L);

        assertEquals(ChallengeStatus.EXPIRED, dto.status());
        assertEquals(25, dto.progressPercent());
    }

    @Test
    void addEntryToChallengeUsesInjectedUserProviderAndPublishesEvent() {
        CyclingChallenge challenge = sampleChallenge(1L, LocalDateTime.of(2026, 6, 20, 10, 0));
        User rider = new User();
        rider.setId(7L);
        rider.setUsername("alex");
        rider.setEmail("alex@velo.ro");
        rider.setFirstName("Alex");
        rider.setLastName("Pop");

        CreateEntryForm form = new CreateEntryForm();
        form.setLoggedKm(new BigDecimal("15.50"));
        form.setAvgSpeedKmh(new BigDecimal("28.0"));
        form.setComment("Tura buna");

        when(challengeRepository.findById(1L)).thenReturn(Optional.of(challenge));
        when(currentUserProvider.getCurrentUserEmail()).thenReturn(Optional.of("alex@velo.ro"));
        when(userRepository.findByEmailIgnoreCase("alex@velo.ro")).thenReturn(Optional.of(rider));
        when(entryRepository.save(any(ChallengeEntry.class))).thenAnswer(inv -> inv.getArgument(0));
        when(challengeRepository.save(any(CyclingChallenge.class))).thenAnswer(inv -> inv.getArgument(0));
        when(challengeRepository.findAll()).thenReturn(List.of(challenge));

        challengeService.addEntryToChallenge(1L, form);

        assertEquals(new BigDecimal("40.50"), challenge.getCurrentTotalKm());
        assertEquals(3, challenge.getParticipantsCount());

        ArgumentCaptor<LiveFeedEventDto> eventCaptor = ArgumentCaptor.forClass(LiveFeedEventDto.class);
        verify(liveFeedPublisher).publish(eq("entry-added"), eventCaptor.capture());
        assertEquals("ENTRY_ADDED", eventCaptor.getValue().type());
        assertEquals(LocalDateTime.of(2026, 6, 15, 10, 0), eventCaptor.getValue().timestamp());
    }

    @Test
    void addEntryToExpiredChallengeThrowsBadRequest() {
        CyclingChallenge expired = sampleChallenge(2L, LocalDateTime.of(2026, 6, 1, 10, 0));
        when(challengeRepository.findById(2L)).thenReturn(Optional.of(expired));

        CreateEntryForm form = new CreateEntryForm();
        form.setLoggedKm(new BigDecimal("10.0"));

        assertThrows(ResponseStatusException.class, () -> challengeService.addEntryToChallenge(2L, form));
        verifyNoInteractions(liveFeedPublisher);
    }

    @Test
    void communityStatsAggregatesActiveAndExpiredChallenges() {
        CyclingChallenge active = sampleChallenge(1L, LocalDateTime.of(2026, 6, 20, 10, 0));
        CyclingChallenge expired = sampleChallenge(2L, LocalDateTime.of(2026, 6, 1, 10, 0));
        when(challengeRepository.findAll()).thenReturn(List.of(active, expired));

        CommunityStatsDto stats = communityStatsService.getStats();

        assertEquals(1, stats.activeChallengesCount());
        assertEquals(2, stats.totalChallengesCount());
        assertEquals(new BigDecimal("50.00"), stats.totalLoggedKm());
        assertEquals(4, stats.totalParticipants());
    }

    @Test
    void getChallengesPageSortsAndPaginatesResults() {
        CyclingChallenge lowKm = sampleChallenge(1L, LocalDateTime.of(2026, 6, 20, 10, 0));
        lowKm.setTitle("Alpha");
        lowKm.setCurrentTotalKm(new BigDecimal("10.00"));

        CyclingChallenge highKm = sampleChallenge(2L, LocalDateTime.of(2026, 6, 25, 10, 0));
        highKm.setTitle("Beta");
        highKm.setCurrentTotalKm(new BigDecimal("300.00"));

        CyclingChallenge midKm = sampleChallenge(3L, LocalDateTime.of(2026, 6, 22, 10, 0));
        midKm.setTitle("Gamma");
        midKm.setCurrentTotalKm(new BigDecimal("120.00"));

        when(challengeRepository.findAll()).thenReturn(List.of(lowKm, highKm, midKm));

        Page<CyclingChallengeDto> firstPage = challengeService.getChallengesPage(
                null, null, null, "kmDesc", PageRequest.of(0, 2)
        );
        Page<CyclingChallengeDto> secondPage = challengeService.getChallengesPage(
                null, null, null, "kmDesc", PageRequest.of(1, 2)
        );

        assertEquals(3, firstPage.getTotalElements());
        assertEquals(2, firstPage.getTotalPages());
        assertEquals(List.of("Beta", "Gamma"), firstPage.getContent().stream().map(CyclingChallengeDto::title).toList());
        assertEquals(List.of("Alpha"), secondPage.getContent().stream().map(CyclingChallengeDto::title).toList());
    }

    private CyclingChallenge sampleChallenge(Long id, LocalDateTime expiresAt) {
        CyclingChallenge c = new CyclingChallenge();
        c.setId(id);
        c.setTitle("Transfagarasan");
        c.setDescription("Traseu montan");
        c.setLocation("Sibiu");
        c.setDifficulty(DifficultyLevel.HARD);
        c.setRouteDistanceKm(new BigDecimal("90.00"));
        c.setTargetTotalKm(new BigDecimal("100.00"));
        c.setCurrentTotalKm(new BigDecimal("25.00"));
        c.setParticipantsCount(2);
        c.setExpiresAt(expiresAt);
        c.setStatus(ChallengeStatus.ACTIVE);
        return c;
    }
}
