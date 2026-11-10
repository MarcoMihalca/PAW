package ro.paw.cycling.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

/**
 * DTO folosit de un utilizator autentificat (USER sau ADMIN) pentru a adauga
 * o tura / kilometri la o provocare activa (POST /api/challenges/{id}/entries).
 */
public record CreateEntryRequestDto(
        @NotNull(message = "Kilometrii parcursi (loggedKm) sunt obligatorii")
        @DecimalMin(value = "0.1", message = "Kilometrii parcursi trebuie sa fie cel putin 0.1 km")
        BigDecimal loggedKm,

        @DecimalMin(value = "1.0", message = "Viteza medie trebuie sa fie pozitiva")
        BigDecimal avgSpeedKmh,

        @Size(max = 300, message = "Comentariul poate avea maxim 300 de caractere")
        String comment
) {
}
