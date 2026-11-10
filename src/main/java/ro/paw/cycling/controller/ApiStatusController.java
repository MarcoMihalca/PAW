package ro.paw.cycling.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class ApiStatusController {

    @GetMapping
    public ResponseEntity<Map<String, Object>> getApiOverview() {
        Map<String, Object> info = new LinkedHashMap<>();
        info.put("application", "Cycling Mobile App - Presentation & Community Portal API");
        info.put("status", "RUNNING");
        info.put("publicEndpoints", List.of(
                "POST /api/auth/login",
                "POST /api/auth/register",
                "GET  /api/features",
                "GET  /api/challenges"
        ));
        info.put("authenticatedUserEndpoints", List.of(
                "GET  /api/auth/me",
                "GET  /api/challenges/{id}/entries",
                "POST /api/challenges/{id}/entries"
        ));
        info.put("adminOnlyEndpoints", List.of(
                "GET    /api/users",
                "POST   /api/challenges",
                "DELETE /api/challenges/{id}",
                "POST   /api/features",
                "DELETE /api/features/{id}"
        ));
        return ResponseEntity.ok(info);
    }
}
