package ro.paw.cycling.controller;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
import ro.paw.cycling.dto.LoginRequestDto;
import ro.paw.cycling.dto.RegisterRequestDto;
import ro.paw.cycling.dto.TokenResponseDto;
import ro.paw.cycling.dto.UserSummaryDto;
import ro.paw.cycling.security.TokenService;
import ro.paw.cycling.service.UserService;

import java.nio.CharBuffer;
import java.util.LinkedHashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "*")
public class AuthController {

    private final AuthenticationManager authenticationManager;
    private final TokenService tokenService;
    private final UserService userService;

    // Constructor-based Dependency Injection
    public AuthController(
            AuthenticationManager authenticationManager,
            TokenService tokenService,
            UserService userService
    ) {
        this.authenticationManager = authenticationManager;
        this.tokenService = tokenService;
        this.userService = userService;
    }

    /**
     * POST /api/auth/login (PUBLIC)
     * Verifica email/username + parola (char[]) si returneaza un token JWT semnat.
     * Curata tabloul char[] din memoria RAM imediat in blocul finally.
     */
    @PostMapping("/login")
    public ResponseEntity<TokenResponseDto> login(@Valid @RequestBody LoginRequestDto request) {
        try {
            Authentication auth = authenticationManager.authenticate(
                    UsernamePasswordAuthenticationToken.unauthenticated(
                            request.email().trim(),
                            CharBuffer.wrap(request.password())
                    )
            );

            String jwtToken = tokenService.generateToken(auth);
            TokenResponseDto response = new TokenResponseDto(
                    jwtToken,
                    "Bearer",
                    tokenService.getExpirationSeconds()
            );
            return ResponseEntity.ok(response);
        } finally {
            // Suprascriem imediat parola din RAM cu '\0' fara sa asteptam Garbage Collector-ul
            request.clearPassword();
        }
    }

    /**
     * POST /api/auth/register (PUBLIC)
     * Creeaza un cont nou de ciclist (cu rolul USER) si parola hash-uita cu BCrypt.
     */
    @PostMapping("/register")
    public ResponseEntity<UserSummaryDto> register(@Valid @RequestBody RegisterRequestDto request) {
        UserSummaryDto createdUser = userService.registerUser(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(createdUser);
    }

    /**
     * GET /api/auth/me (DOAR UTILIZATORI LOGATI - necesita token JWT)
     * Returneaza identitatea si rolurile utilizatorului extras din token-ul JWT.
     */
    @GetMapping("/me")
    public ResponseEntity<Map<String, Object>> getCurrentUser(@AuthenticationPrincipal Jwt jwt) {
        UserSummaryDto profile = userService.getUserByEmail(jwt.getSubject());

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("email", jwt.getSubject());
        result.put("roles", jwt.getClaimAsStringList("roles"));
        result.put("issuedAt", jwt.getIssuedAt());
        result.put("expiresAt", jwt.getExpiresAt());
        result.put("profile", profile);
        return ResponseEntity.ok(result);
    }
}
