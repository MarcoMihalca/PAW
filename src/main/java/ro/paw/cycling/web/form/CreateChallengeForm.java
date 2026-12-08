package ro.paw.cycling.web.form;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.springframework.format.annotation.DateTimeFormat;
import ro.paw.cycling.domain.enums.DifficultyLevel;
import ro.paw.cycling.dto.CreateChallengeRequestDto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class CreateChallengeForm {

    @NotBlank(message = "Titlul provocării este obligatoriu")
    private String title;

    @NotBlank(message = "Descrierea este obligatorie")
    private String description;

    @NotBlank(message = "Locația este obligatorie")
    private String location;

    @NotNull(message = "Dificultatea este obligatorie")
    private DifficultyLevel difficulty = DifficultyLevel.MEDIUM;

    @NotNull(message = "Distanța traseului este obligatorie")
    @DecimalMin(value = "1.0", message = "Distanța traseului trebuie să fie cel puțin 1 km")
    private BigDecimal routeDistanceKm;

    @NotNull(message = "Diferența de nivel este obligatorie")
    @Min(value = 0, message = "Diferența de nivel nu poate fi negativă")
    private Integer elevationGainM;

    @NotNull(message = "Obiectivul total de km al comunității este obligatoriu")
    @DecimalMin(value = "10.0", message = "Obiectivul total trebuie să fie cel puțin 10 km")
    private BigDecimal targetTotalKm;

    @DateTimeFormat(pattern = "yyyy-MM-dd'T'HH:mm")
    private LocalDateTime expiresAt;

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }

    public DifficultyLevel getDifficulty() { return difficulty; }
    public void setDifficulty(DifficultyLevel difficulty) { this.difficulty = difficulty; }

    public BigDecimal getRouteDistanceKm() { return routeDistanceKm; }
    public void setRouteDistanceKm(BigDecimal routeDistanceKm) { this.routeDistanceKm = routeDistanceKm; }

    public Integer getElevationGainM() { return elevationGainM; }
    public void setElevationGainM(Integer elevationGainM) { this.elevationGainM = elevationGainM; }

    public BigDecimal getTargetTotalKm() { return targetTotalKm; }
    public void setTargetTotalKm(BigDecimal targetTotalKm) { this.targetTotalKm = targetTotalKm; }

    public LocalDateTime getExpiresAt() { return expiresAt; }
    public void setExpiresAt(LocalDateTime expiresAt) { this.expiresAt = expiresAt; }

    public CreateChallengeRequestDto toDto() {
        return new CreateChallengeRequestDto(
                title,
                description,
                location,
                difficulty,
                routeDistanceKm,
                elevationGainM,
                targetTotalKm,
                expiresAt
        );
    }
}
