package ro.paw.cycling.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import ro.paw.cycling.domain.enums.DifficultyLevel;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * DTO folosit de ADMIN pentru a crea o provocare noua de ciclism (POST /api/challenges).
 */
public record CreateChallengeRequestDto(
        @NotBlank(message = "Titlul provocarii este obligatoriu")
        String title,

        @NotBlank(message = "Descrierea este obligatorie")
        String description,

        @NotBlank(message = "Locatia este obligatorie")
        String location,

        @NotNull(message = "Dificultatea este obligatorie (EASY, MEDIUM, HARD, PRO)")
        DifficultyLevel difficulty,

        @NotNull(message = "Distanta traseului este obligatorie")
        @DecimalMin(value = "1.0", message = "Distanta traseului trebuie sa fie cel putin 1 km")
        BigDecimal routeDistanceKm,

        @NotNull(message = "Diferenta de nivel este obligatorie")
        @Min(value = 0, message = "Diferenta de nivel nu poate fi negativa")
        Integer elevationGainM,

        @NotNull(message = "Obiectivul total de km al comunitatii este obligatoriu")
        @DecimalMin(value = "10.0", message = "Obiectivul total trebuie sa fie cel putin 10 km")
        BigDecimal targetTotalKm,

        LocalDateTime expiresAt
) {
}
