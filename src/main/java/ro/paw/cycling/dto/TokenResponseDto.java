package ro.paw.cycling.dto;

/**
 * DTO returnat la autentificarea cu succes (POST /api/auth/login).
 * Contine token-ul JWT semnat, tipul ("Bearer") si timpul de expirare in secunde.
 */
public record TokenResponseDto(
        String accessToken,
        String tokenType,
        long expiresIn
) {
}
