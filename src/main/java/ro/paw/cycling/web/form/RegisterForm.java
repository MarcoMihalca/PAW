package ro.paw.cycling.web.form;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import ro.paw.cycling.dto.RegisterRequestDto;

public class RegisterForm {

    @NotBlank(message = "Username-ul este obligatoriu")
    @Size(min = 3, max = 50, message = "Username-ul trebuie să aibă între 3 și 50 de caractere")
    private String username;

    @NotBlank(message = "Email-ul este obligatoriu")
    @Email(message = "Formatul adresei de email este invalid")
    private String email;

    @NotBlank(message = "Parola este obligatorie")
    @Size(min = 6, max = 100, message = "Parola trebuie să aibă minim 6 caractere")
    private String password;

    @NotBlank(message = "Prenumele este obligatoriu")
    private String firstName;

    @NotBlank(message = "Numele este obligatoriu")
    private String lastName;

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    public String getFirstName() { return firstName; }
    public void setFirstName(String firstName) { this.firstName = firstName; }

    public String getLastName() { return lastName; }
    public void setLastName(String lastName) { this.lastName = lastName; }

    public RegisterRequestDto toDto() {
        return new RegisterRequestDto(
                username,
                email,
                password != null ? password.toCharArray() : new char[0],
                firstName,
                lastName
        );
    }
}
