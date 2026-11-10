package ro.paw.cycling.service;

import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import ro.paw.cycling.domain.entity.User;
import ro.paw.cycling.domain.enums.UserRole;
import ro.paw.cycling.dto.RegisterRequestDto;
import ro.paw.cycling.dto.UserSummaryDto;
import ro.paw.cycling.repository.UserRepository;

import java.nio.CharBuffer;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    // Constructor-based Dependency Injection
    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    /**
     * Doar un utilizator cu rolul ADMIN poate vedea lista tuturor utilizatorilor.
     * A doua linie de aparare (@PreAuthorize) pe langa regula din SecurityConfig.
     */
    @PreAuthorize("hasRole('ADMIN')")
    public List<UserSummaryDto> getAllUsers() {
        return userRepository.findAll()
                .stream()
                .map(UserSummaryDto::fromEntity)
                .toList();
    }

    @PreAuthorize("hasRole('ADMIN')")
    public UserSummaryDto getUserById(Long id) {
        return userRepository.findById(id)
                .map(UserSummaryDto::fromEntity)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Utilizatorul cu id=" + id + " nu a fost gasit."
                ));
    }

    public UserSummaryDto getUserByEmail(String email) {
        return userRepository.findByEmailIgnoreCase(email)
                .map(UserSummaryDto::fromEntity)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Utilizatorul cu email=" + email + " nu a fost gasit."
                ));
    }

    /**
     * Inregistreaza un cont nou cu rolul USER (nu se poate crea cont de ADMIN prin inregistrare).
     * Foloseste CharBuffer peste char[] pentru a genera hash-ul BCrypt si curata char[] in finally.
     */
    @Transactional
    public UserSummaryDto registerUser(RegisterRequestDto request) {
        try {
            String normalizedEmail = request.email().trim().toLowerCase();
            String normalizedUsername = request.username().trim();

            if (userRepository.existsByEmailIgnoreCase(normalizedEmail)) {
                throw new ResponseStatusException(
                        HttpStatus.CONFLICT,
                        "Exista deja un cont cu adresa de email: " + normalizedEmail
                );
            }
            if (userRepository.existsByUsernameIgnoreCase(normalizedUsername)) {
                throw new ResponseStatusException(
                        HttpStatus.CONFLICT,
                        "Exista deja un cont cu username-ul: " + normalizedUsername
                );
            }

            // CharBuffer.wrap(char[]) permite trimiterea parolei catre PasswordEncoder fara a crea un String imutabil
            String passwordHash = passwordEncoder.encode(CharBuffer.wrap(request.password()));

            User newUser = new User();
            newUser.setUsername(normalizedUsername);
            newUser.setEmail(normalizedEmail);
            newUser.setPasswordHash(passwordHash);
            newUser.setFirstName(request.firstName().trim());
            newUser.setLastName(request.lastName().trim());
            newUser.setRole(UserRole.USER);

            User savedUser = userRepository.save(newUser);
            return UserSummaryDto.fromEntity(savedUser);
        } finally {
            // Suprascriem imediat caracterele parolei din memoria RAM cu '\0'
            request.clearPassword();
        }
    }
}
