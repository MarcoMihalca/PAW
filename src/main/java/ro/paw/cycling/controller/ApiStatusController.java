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
        info.put("endpoints", List.of(
                "GET /api/features",
                "GET /api/features?highlighted=true",
                "GET /api/features?category=NAVIGATION",
                "GET /api/challenges",
                "GET /api/challenges?search=Transfagarasan",
                "GET /api/challenges?difficulty=PRO",
                "GET /api/challenges/1",
                "GET /api/challenges/1/entries",
                "GET /api/users"
        ));
        return ResponseEntity.ok(info);
    }
}
