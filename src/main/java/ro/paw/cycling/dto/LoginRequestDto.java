package ro.paw.cycling.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;

import java.util.Arrays;

/**
 * DTO pentru cererea de Login (POST /api/auth/login).
 * Foloseste char[] pentru parola astfel incat caracterele din memoria RAM sa poata fi
 * suprascrise imediat cu '\0' (clearPassword()), fara a astepta Garbage Collector-ul.
 */
public record LoginRequestDto(
        @NotBlank(message = "Email-ul sau username-ul este obligatoriu")
        String email,

        @NotEmpty(message = "Parola este obligatorie")
        char[] password
) {
    public void clearPassword() {
        if (password != null) {
            Arrays.fill(password, '\0');
        }
    }
}
