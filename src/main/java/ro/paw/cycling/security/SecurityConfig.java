package ro.paw.cycling.security;

import com.nimbusds.jose.jwk.source.ImmutableSecret;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.factory.PasswordEncoderFactories;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.oauth2.server.resource.authentication.JwtGrantedAuthoritiesConverter;
import org.springframework.security.web.SecurityFilterChain;

import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;

@Configuration
@EnableMethodSecurity // Activeaza @PreAuthorize la nivel de metoda in Service
public class SecurityConfig {

    /**
     * Lantul de filtre de securitate pentru API (Stateless cu JWT).
     * Imparte rutele pe 3 niveluri clare de acces:
     * 1. PUBLIC (permitAll)
     * 2. DOAR UTILIZATORI LOGATI (authenticated: USER sau ADMIN)
     * 3. DOAR ADMIN (hasRole("ADMIN"))
     */
    @Bean
    public SecurityFilterChain apiSecurityFilterChain(
            HttpSecurity http,
            JwtAuthenticationConverter jwtAuthenticationConverter,
            ProblemDetailSecurityHandler securityErrorHandler
    ) throws Exception {
        http
                .authorizeHttpRequests(auth -> auth
                        // 1. Rute PUBLICE (accesibile oricui, fara login)
                        .requestMatchers("/error").permitAll()
                        .requestMatchers("/swagger-ui.html", "/swagger-ui/**", "/v3/api-docs/**").permitAll()
                        .requestMatchers(HttpMethod.GET, "/api").permitAll()
                        .requestMatchers(HttpMethod.POST, "/api/auth/login", "/api/auth/register").permitAll()
                        .requestMatchers(HttpMethod.GET, "/api/features", "/api/features/*").permitAll()
                        .requestMatchers(HttpMethod.GET, "/api/challenges", "/api/challenges/*").permitAll()

                        // 2. Rute pentru UTILIZATORI LOGATI (necesita token JWT valid - USER sau ADMIN)
                        .requestMatchers(HttpMethod.GET, "/api/auth/me").authenticated()
                        .requestMatchers(HttpMethod.GET, "/api/challenges/*/entries").authenticated()
                        .requestMatchers(HttpMethod.POST, "/api/challenges/*/entries").hasAnyRole("USER", "ADMIN")

                        // 3. Rute exclusiv pentru ADMIN (necesita token JWT cu rolul ADMIN)
                        .requestMatchers("/api/users/**").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.POST, "/api/challenges/**", "/api/features/**").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.PUT, "/api/challenges/**", "/api/features/**").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.DELETE, "/api/challenges/**", "/api/features/**").hasRole("ADMIN")

                        // Orice alta cerere neacoperita mai sus necesita rolul ADMIN
                        .anyRequest().hasRole("ADMIN")
                )
                .oauth2ResourceServer(rs -> rs
                        .jwt(jwt -> jwt.jwtAuthenticationConverter(jwtAuthenticationConverter))
                        .authenticationEntryPoint(securityErrorHandler) // 401 JSON ProblemDetail
                        .accessDeniedHandler(securityErrorHandler)      // 403 JSON ProblemDetail
                )
                .exceptionHandling(ex -> ex
                        .authenticationEntryPoint(securityErrorHandler)
                        .accessDeniedHandler(securityErrorHandler)
                )
                // API Stateless: identitatea sta in token-ul JWT, nu in sesiune pe server
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                // Fara cookie-uri de sesiune -> nu este necesar CSRF pe API-ul JWT
                .csrf(csrf -> csrf.disable());

        return http.build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        // DelegatingPasswordEncoder (foloseste implicit {bcrypt})
        return PasswordEncoderFactories.createDelegatingPasswordEncoder();
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }

    @Bean
    public SecretKey jwtSecretKey(@Value("${app.jwt.secret}") String secret) {
        byte[] bytes = secret.getBytes(StandardCharsets.UTF_8);
        if (bytes.length < 32) {
            throw new IllegalStateException("app.jwt.secret trebuie sa aiba minim 32 de octeti pentru HMAC-SHA256");
        }
        return new SecretKeySpec(bytes, "HmacSHA256");
    }

    @Bean
    public JwtEncoder jwtEncoder(SecretKey secretKey) {
        return new NimbusJwtEncoder(new ImmutableSecret<>(secretKey));
    }

    @Bean
    public JwtDecoder jwtDecoder(SecretKey secretKey) {
        return NimbusJwtDecoder.withSecretKey(secretKey)
                .macAlgorithm(MacAlgorithm.HS256)
                .build();
    }

    /**
     * Transforma claim-ul "roles": ["ADMIN"] din JWT in autoritatea Spring Security "ROLE_ADMIN".
     */
    @Bean
    public JwtAuthenticationConverter jwtAuthenticationConverter() {
        JwtGrantedAuthoritiesConverter rolesConverter = new JwtGrantedAuthoritiesConverter();
        rolesConverter.setAuthoritiesClaimName("roles");
        rolesConverter.setAuthorityPrefix("ROLE_");

        JwtAuthenticationConverter converter = new JwtAuthenticationConverter();
        converter.setJwtGrantedAuthoritiesConverter(rolesConverter);
        return converter;
    }
}
