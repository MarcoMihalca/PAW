package ro.paw.cycling.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import ro.paw.cycling.repository.ChallengeEntryRepository;
import ro.paw.cycling.repository.CyclingChallengeRepository;
import ro.paw.cycling.repository.UserRepository;
import ro.paw.cycling.security.CurrentUserProvider;
import ro.paw.cycling.security.SecurityConfig;
import ro.paw.cycling.service.CommunityStatsService;
import ro.paw.cycling.service.CyclingChallengeService;
import ro.paw.cycling.service.LiveFeedPublisher;

import java.time.Clock;

import static org.mockito.Mockito.mock;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(CyclingChallengeRestController.class)
@Import({
        SecurityConfig.class,
        ApiExceptionHandler.class,
        CyclingChallengeRestIntegrationTest.TestBeansConfig.class
})
class CyclingChallengeRestIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void unauthenticatedRequestToEntriesReturns401ProblemDetail() throws Exception {
        mockMvc.perform(get("/api/challenges/1/entries"))
                .andExpect(status().isUnauthorized())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.status").value(401))
                .andExpect(jsonPath("$.title").value("Unauthorized"))
                .andExpect(jsonPath("$.instance").value("/api/challenges/1/entries"));
    }

    @Test
    @WithMockUser(username = "alex.ionescu@veloapp.ro", roles = "USER")
    void userRoleCannotCreateChallengeAndReturns403ProblemDetail() throws Exception {
        String validPayload = """
                {
                  "title": "Transalpina KOM",
                  "description": "Traseu alpin",
                  "location": "Novaci - Ranca",
                  "difficulty": "PRO",
                  "routeDistanceKm": 34.0,
                  "elevationGainM": 1550,
                  "targetTotalKm": 1000.0
                }
                """;

        mockMvc.perform(post("/api/challenges")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(validPayload))
                .andExpect(status().isForbidden())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.status").value(403))
                .andExpect(jsonPath("$.title").value("Forbidden"))
                .andExpect(jsonPath("$.instance").value("/api/challenges"));
    }

    @TestConfiguration
    static class TestBeansConfig {

        @Bean
        CyclingChallengeService cyclingChallengeService(Clock clock) {
            CyclingChallengeRepository challengeRepository = mock(CyclingChallengeRepository.class);
            CommunityStatsService statsService = new CommunityStatsService(challengeRepository, clock);
            return new CyclingChallengeService(
                    challengeRepository,
                    mock(ChallengeEntryRepository.class),
                    mock(UserRepository.class),
                    mock(LiveFeedPublisher.class),
                    statsService,
                    mock(CurrentUserProvider.class),
                    clock
            );
        }
    }
}
