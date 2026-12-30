package ro.paw.cycling.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.server.ResponseStatusException;
import ro.paw.cycling.domain.entity.User;
import ro.paw.cycling.domain.enums.UserRole;
import ro.paw.cycling.dto.UserSummaryDto;
import ro.paw.cycling.repository.UserRepository;
import ro.paw.cycling.web.form.RegisterForm;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepository;
    @Mock
    private PasswordEncoder passwordEncoder;

    private UserService userService;

    @BeforeEach
    void setUp() {
        userService = new UserService(userRepository, passwordEncoder);
    }

    @Test
    void registerUserHashesPasswordAndAssignsUserRole() {
        RegisterForm form = new RegisterForm();
        form.setUsername("  mihai_bike  ");
        form.setEmail("  Mihai@VeloApp.RO ");
        form.setPassword("secret123");
        form.setFirstName("Mihai");
        form.setLastName("Enescu");

        when(userRepository.existsByEmailIgnoreCase("mihai@veloapp.ro")).thenReturn(false);
        when(userRepository.existsByUsernameIgnoreCase("mihai_bike")).thenReturn(false);
        when(passwordEncoder.encode(any(CharSequence.class))).thenReturn("{bcrypt}$2a$10$hashedValue");
        when(userRepository.save(any(User.class))).thenAnswer(inv -> {
            User saved = inv.getArgument(0);
            saved.setId(10L);
            return saved;
        });

        UserSummaryDto result = userService.registerUser(form);

        ArgumentCaptor<User> userCaptor = ArgumentCaptor.forClass(User.class);
        verify(userRepository).save(userCaptor.capture());

        User persisted = userCaptor.getValue();
        assertEquals("mihai@veloapp.ro", persisted.getEmail());
        assertEquals("mihai_bike", persisted.getUsername());
        assertEquals("{bcrypt}$2a$10$hashedValue", persisted.getPasswordHash());
        assertEquals(UserRole.USER, persisted.getRole());

        assertEquals(10L, result.id());
        assertEquals("mihai@veloapp.ro", result.email());
        assertEquals(UserRole.USER, result.role());
    }

    @Test
    void registerUserThrowsConflictWhenEmailAlreadyExists() {
        RegisterForm form = new RegisterForm();
        form.setUsername("alex_nou");
        form.setEmail("alex.ionescu@veloapp.ro");
        form.setPassword("secret123");
        form.setFirstName("Alex");
        form.setLastName("Ionescu");

        when(userRepository.existsByEmailIgnoreCase("alex.ionescu@veloapp.ro")).thenReturn(true);

        ResponseStatusException ex = assertThrows(
                ResponseStatusException.class,
                () -> userService.registerUser(form)
        );

        assertEquals(HttpStatus.CONFLICT, ex.getStatusCode());
        verify(userRepository, never()).save(any());
        verifyNoInteractions(passwordEncoder);
    }
}
