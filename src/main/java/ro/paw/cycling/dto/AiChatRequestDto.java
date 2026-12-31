package ro.paw.cycling.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Cerere de chat trimisă către Asistentul AI VeloApp (POST /api/ai/chat).
 */
public record AiChatRequestDto(
        @NotBlank(message = "Mesajul nu poate fi gol")
        @Size(max = 500, message = "Mesajul poate avea maxim 500 de caractere")
        String message
) {
}
