package ro.paw.cycling.integration;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import ro.paw.cycling.domain.entity.CyclingChallenge;
import ro.paw.cycling.repository.CyclingChallengeRepository;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Teste de integrare complete cu Testcontainers pe aceeași imagine PostgreSQL 16
 * ca în producție (rulează real migrațiile Flyway V1-V6 și Hibernate validate).
 */
@SpringBootTest
@AutoConfigureMockMvc
@Testcontainers
class PostgresContainerIntegrationTest {

    @Container
    @ServiceConnection
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:16-alpine");

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private CyclingChallengeRepository challengeRepository;

    @Test
    void flywayMigrationsAndPaginatedChallengesEndpointWorkOnRealPostgres() throws Exception {
        assertTrue(postgres.isRunning());

        mockMvc.perform(get("/api/challenges")
                        .param("sort", "kmDesc")
                        .param("page", "0")
                        .param("size", "2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(4))
                .andExpect(jsonPath("$.totalPages").value(2))
                .andExpect(jsonPath("$.content.length()").value(2))
                .andExpect(jsonPath("$.content[0].title")
                        .value("King of the Mountain: Ascensiunea Transfagarasan"));
    }

    @Test
    @WithMockUser(username = "alex.ionescu@veloapp.ro", roles = "USER")
    void addingEntryPersistsInRealPostgresAndUpdatesChallengeTotals() throws Exception {
        CyclingChallenge before = challengeRepository.findById(1L).orElseThrow();
        BigDecimal initialKm = before.getCurrentTotalKm();
        int initialParticipants = before.getParticipantsCount();

        String entryJson = """
                {
                  "loggedKm": 10.00,
                  "avgSpeedKmh": 29.5,
                  "comment": "Tură verificată prin Testcontainers pe PostgreSQL 16"
                }
                """;

        mockMvc.perform(post("/api/challenges/1/entries")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(entryJson))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.loggedKm").value(10.0))
                .andExpect(jsonPath("$.username").value("alex_rider"));

        CyclingChallenge after = challengeRepository.findById(1L).orElseThrow();
        assertEquals(0, initialKm.add(new BigDecimal("10.00")).compareTo(after.getCurrentTotalKm()));
        assertEquals(initialParticipants + 1, after.getParticipantsCount());
    }
}
