package ro.paw.cycling.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;

import java.util.Arrays;

/**
 * DTO pentru inregistrarea unui utilizator nou (POST /api/auth/register).
 * Foloseste char[] pentru parola, curatat explicit dupa generarea hash-ului BCrypt.
 */
public record RegisterRequestDto(
        @NotBlank(message = "Username-ul este obligatoriu")
        @Size(min = 3, max = 50, message = "Username-ul trebuie sa aiba intre 3 si 50 de caractere")
        String username,

        @NotBlank(message = "Email-ul este obligatoriu")
        @Email(message = "Formatul adresei de email este invalid")
        String email,

        @NotEmpty(message = "Parola este obligatorie")
        @Size(min = 6, max = 100, message = "Parola trebuie sa aiba minim 6 caractere")
        char[] password,

        @NotBlank(message = "Prenumele (firstName) este obligatoriu")
        String firstName,

        @NotBlank(message = "Numele (lastName) este obligatoriu")
        String lastName
) {
    public void clearPassword() {
        if (password != null) {
            Arrays.fill(password, '\0');
        }
    }
}
