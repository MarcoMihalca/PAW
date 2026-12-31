package ro.paw.cycling.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.beans.factory.ObjectProvider;
import ro.paw.cycling.domain.entity.AppFeature;
import ro.paw.cycling.domain.entity.ChallengeEntry;
import ro.paw.cycling.domain.entity.CyclingChallenge;
import ro.paw.cycling.domain.entity.User;
import ro.paw.cycling.domain.enums.ChallengeStatus;
import ro.paw.cycling.domain.enums.DifficultyLevel;
import ro.paw.cycling.domain.enums.FeatureCategory;
import ro.paw.cycling.domain.enums.UserRole;
import ro.paw.cycling.dto.AiChatResponseDto;
import ro.paw.cycling.repository.AppFeatureRepository;
import ro.paw.cycling.repository.ChallengeEntryRepository;
import ro.paw.cycling.repository.CyclingChallengeRepository;
import ro.paw.cycling.repository.UserRepository;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CyclingAiServiceTest {

    private static final Clock FIXED_CLOCK =
            Clock.fixed(Instant.parse("2026-12-31T10:00:00Z"), ZoneOffset.UTC);

    private static final ObjectProvider<ChatClient.Builder> EMPTY_BUILDER_PROVIDER = new ObjectProvider<>() {
        @Override
        public ChatClient.Builder getObject() { return null; }
        @Override
        public ChatClient.Builder getObject(Object... args) { return null; }
        @Override
        public ChatClient.Builder getIfAvailable() { return null; }
        @Override
        public ChatClient.Builder getIfUnique() { return null; }
    };

    @Mock
    private CyclingChallengeRepository challengeRepository;
    @Mock
    private ChallengeEntryRepository entryRepository;
    @Mock
    private UserRepository userRepository;
    @Mock
    private AppFeatureRepository appFeatureRepository;

    @Test
    void askReturnsFriendlyMessageWhenApiKeyIsNotConfigured() {
        CommunityStatsService statsService = new CommunityStatsService(challengeRepository, FIXED_CLOCK);
        CyclingAiService aiService = new CyclingAiService(
                EMPTY_BUILDER_PROVIDER,
                challengeRepository,
                entryRepository,
                userRepository,
                appFeatureRepository,
                statsService,
                FIXED_CLOCK,
                "not-configured",
                "gemini-3.5-flash-lite"
        );

        AiChatResponseDto response = aiService.ask("Ce provocari exista?");

        assertFalse(response.aiEnabled());
        assertTrue(response.reply().contains("GEMINI_API_KEY"));
    }

    @Test
    void buildVeloAppContextIncludesDomainDataAndNeverExposesSecretsOrEmails() {
        User rider = new User();
        rider.setId(2L);
        rider.setUsername("alex_rider");
        rider.setEmail("alex.secret@veloapp.ro");
        rider.setPasswordHash("{bcrypt}$2a$10$superSecretHash");
        rider.setFirstName("Alex");
        rider.setLastName("Ionescu");
        rider.setRole(UserRole.USER);

        CyclingChallenge challenge = new CyclingChallenge();
        challenge.setId(1L);
        challenge.setTitle("Transfagarasan KOM");
        challenge.setLocation("Sibiu");
        challenge.setDifficulty(DifficultyLevel.PRO);
        challenge.setRouteDistanceKm(new BigDecimal("90.50"));
        challenge.setElevationGainM(2150);
        challenge.setTargetTotalKm(new BigDecimal("2500.00"));
        challenge.setCurrentTotalKm(new BigDecimal("125.00"));
        challenge.setParticipantsCount(1);
        challenge.setExpiresAt(LocalDateTime.of(2027, 1, 19, 23, 59));
        challenge.setStatus(ChallengeStatus.ACTIVE);

        ChallengeEntry entry = new ChallengeEntry();
        entry.setUser(rider);
        entry.setChallenge(challenge);
        entry.setLoggedKm(new BigDecimal("125.00"));
        entry.setAvgSpeedKmh(new BigDecimal("26.40"));
        entry.setComment("Urcare superba");

        AppFeature feature = new AppFeature();
        feature.setTitle("Tracking GPS");
        feature.setCategory(FeatureCategory.NAVIGATION);
        feature.setAppVersion("v2.1.0");
        feature.setDescription("Harti offline");

        when(challengeRepository.findAll()).thenReturn(List.of(challenge));
        when(userRepository.findAll()).thenReturn(List.of(rider));
        when(entryRepository.findAll()).thenReturn(List.of(entry));
        when(appFeatureRepository.findAllByOrderByDisplayOrderAsc()).thenReturn(List.of(feature));

        CommunityStatsService statsService = new CommunityStatsService(challengeRepository, FIXED_CLOCK);
        CyclingAiService aiService = new CyclingAiService(
                EMPTY_BUILDER_PROVIDER,
                challengeRepository,
                entryRepository,
                userRepository,
                appFeatureRepository,
                statsService,
                FIXED_CLOCK,
                "not-configured",
                "gemini-3.5-flash-lite"
        );

        String context = aiService.buildVeloAppContext();

        assertTrue(context.contains("Transfagarasan KOM"));
        assertTrue(context.contains("@alex_rider"));
        assertTrue(context.contains("Urcare superba"));
        assertTrue(context.contains("Tracking GPS"));
        assertFalse(context.contains("superSecretHash"));
        assertFalse(context.contains("alex.secret@veloapp.ro"));
    }
}
