package ro.paw.cycling.security;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ProblemDetail;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.factory.PasswordEncoderFactories;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.util.matcher.AntPathRequestMatcher;

import java.io.IOException;
import java.net.URI;

@Configuration
@EnableMethodSecurity // Activeaza @PreAuthorize la nivel de metoda in Service
public class SecurityConfig {

    /**
     * Securitate Web Session (Stateful) pentru interfata Thymeleaf + HTTP Basic / Session pentru API REST & Swagger:
     * - Autentificare cu formular (/login) + cookie de sesiune JSESSIONID
     * - Protectie CSRF activa pe formularele Thymeleaf (ignorata doar pe /api/** pentru apeluri REST/Swagger)
     * - Răspunsuri ProblemDetail (401/403) pentru rutele /api/**
     * - Parole criptate cu BCrypt
     */
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http, ObjectMapper objectMapper) throws Exception {
        AntPathRequestMatcher apiMatcher = new AntPathRequestMatcher("/api/**");
        AuthenticationEntryPoint apiAuthEntryPoint = (req, res, authEx) -> writeProblemDetail(
                objectMapper, req, res, HttpStatus.UNAUTHORIZED,
                "Autentificarea este necesară pentru această resursă."
        );

        http
                .csrf(csrf -> csrf.ignoringRequestMatchers(apiMatcher))
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/css/**", "/favicon.svg", "/error").permitAll()
                        .requestMatchers("/swagger-ui.html", "/swagger-ui/**", "/v3/api-docs/**").permitAll()
                        .requestMatchers("/", "/challenges", "/challenges/*", "/assistant", "/login", "/register", "/sse/**").permitAll()
                        .requestMatchers(HttpMethod.POST, "/api/ai/chat").permitAll()
                        .requestMatchers(HttpMethod.GET, "/api/features", "/api/features/*").permitAll()
                        .requestMatchers(HttpMethod.GET, "/api/challenges", "/api/challenges/*").permitAll()
                        .requestMatchers(HttpMethod.GET, "/api/challenges/*/entries").hasAnyRole("USER", "ADMIN")
                        .requestMatchers(HttpMethod.POST, "/challenges/*/entries", "/api/challenges/*/entries").hasAnyRole("USER", "ADMIN")
                        .requestMatchers("/admin/**", "/api/users/**").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.POST, "/api/features", "/api/challenges").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.DELETE, "/api/features/*", "/api/challenges/*").hasRole("ADMIN")
                        .anyRequest().authenticated()
                )
                .httpBasic(basic -> basic.authenticationEntryPoint(apiAuthEntryPoint))
                .formLogin(form -> form
                        .loginPage("/login")
                        .loginProcessingUrl("/login")
                        .usernameParameter("email")
                        .passwordParameter("password")
                        .defaultSuccessUrl("/", false)
                        .failureUrl("/login?error")
                        .permitAll()
                )
                .logout(logout -> logout
                        .logoutUrl("/logout")
                        .logoutSuccessUrl("/?logout")
                        .invalidateHttpSession(true)
                        .deleteCookies("JSESSIONID")
                        .permitAll()
                )
                .exceptionHandling(ex -> ex
                        .defaultAuthenticationEntryPointFor(apiAuthEntryPoint, apiMatcher)
                        .defaultAccessDeniedHandlerFor(
                                (req, res, deniedEx) -> writeProblemDetail(
                                        objectMapper, req, res, HttpStatus.FORBIDDEN,
                                        "Nu ai permisiunile necesare pentru această operație."
                                ),
                                apiMatcher
                        )
                );

        return http.build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return PasswordEncoderFactories.createDelegatingPasswordEncoder();
    }

    private void writeProblemDetail(
            ObjectMapper objectMapper,
            HttpServletRequest request,
            HttpServletResponse response,
            HttpStatus status,
            String detail
    ) throws IOException {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(status, detail);
        problem.setTitle(status.getReasonPhrase());
        problem.setInstance(URI.create(request.getRequestURI()));

        response.setStatus(status.value());
        response.setContentType(MediaType.APPLICATION_PROBLEM_JSON_VALUE);
        objectMapper.writeValue(response.getOutputStream(), problem);
    }
}
