package ro.paw.cycling.security;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ProblemDetail;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.net.URI;

/**
 * Trateaza erorile de securitate aparute in filtrele Spring Security (inainte de Controller)
 * si le returneaza in format standard JSON ProblemDetail (RFC 7807):
 * - 401 Unauthorized: lipseste token-ul JWT sau este invalid/expirat
 * - 403 Forbidden: utilizatorul este autentificat, dar nu are rolul necesar (ex. USER pe ruta de ADMIN)
 */
@Component
public class ProblemDetailSecurityHandler implements AuthenticationEntryPoint, AccessDeniedHandler {

    private final ObjectMapper objectMapper;

    // Constructor-based Dependency Injection
    public ProblemDetailSecurityHandler(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    @Override
    public void commence(
            HttpServletRequest request,
            HttpServletResponse response,
            AuthenticationException authException
    ) throws IOException {
        response.setHeader("WWW-Authenticate", "Bearer");
        writeProblemDetail(
                request,
                response,
                HttpStatus.UNAUTHORIZED,
                "Neautentificat (401)",
                "Trebuie sa fiti autentificat. Trimiteti un token JWT valid in header-ul Authorization: Bearer <token>"
        );
    }

    @Override
    public void handle(
            HttpServletRequest request,
            HttpServletResponse response,
            AccessDeniedException accessDeniedException
    ) throws IOException {
        writeProblemDetail(
                request,
                response,
                HttpStatus.FORBIDDEN,
                "Acces interzis (403)",
                "Contul dumneavoastra nu are permisiunea (rolul) necesara pentru aceasta operatie."
        );
    }

    private void writeProblemDetail(
            HttpServletRequest request,
            HttpServletResponse response,
            HttpStatus status,
            String title,
            String detail
    ) throws IOException {
        ProblemDetail problemDetail = ProblemDetail.forStatusAndDetail(status, detail);
        problemDetail.setTitle(title);
        problemDetail.setInstance(URI.create(request.getRequestURI()));

        response.setStatus(status.value());
        response.setContentType(MediaType.APPLICATION_PROBLEM_JSON_VALUE);
        response.setCharacterEncoding("UTF-8");
        objectMapper.writeValue(response.getOutputStream(), problemDetail);
    }
}
