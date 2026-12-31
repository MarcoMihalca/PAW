package ro.paw.cycling.dto;

/**
 * Răspuns returnat de Asistentul AI VeloApp (Spring AI + Google Gemini).
 */
public record AiChatResponseDto(
        String reply,
        boolean aiEnabled,
        String model
) {
}
