package ro.paw.cycling.security;

import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ro.paw.cycling.repository.UserRepository;

@Service
public class CustomUserDetailsService implements UserDetailsService {

    private final UserRepository userRepository;

    // Constructor-based Dependency Injection
    public CustomUserDetailsService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    /**
     * Incarca utilizatorul din baza de date dupa email sau username.
     * Transforma rolul din DB (ADMIN / USER) in autoritatea Spring Security (ROLE_ADMIN / ROLE_USER).
     */
    @Override
    @Transactional(readOnly = true)
    public UserDetails loadUserByUsername(String identifier) throws UsernameNotFoundException {
        String trimmed = identifier == null ? "" : identifier.trim();

        return userRepository.findByEmailIgnoreCase(trimmed)
                .or(() -> userRepository.findByUsernameIgnoreCase(trimmed))
                .map(u -> org.springframework.security.core.userdetails.User
                        .withUsername(u.getEmail())
                        .password(u.getPasswordHash())
                        .roles(u.getRole().name()) // ADMIN -> ROLE_ADMIN, USER -> ROLE_USER
                        .build())
                .orElseThrow(() -> new UsernameNotFoundException("Utilizator inexistent: " + trimmed));
    }
}
