package ro.paw.cycling.controller;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import ro.paw.cycling.domain.enums.FeatureCategory;
import ro.paw.cycling.dto.AppFeatureDto;
import ro.paw.cycling.dto.CreateFeatureRequestDto;
import ro.paw.cycling.service.AppFeatureService;

import java.util.List;

@RestController
@RequestMapping("/api/features")
@CrossOrigin(origins = "*")
public class AppFeatureController {

    private final AppFeatureService appFeatureService;

    // Constructor-based Dependency Injection
    public AppFeatureController(AppFeatureService appFeatureService) {
        this.appFeatureService = appFeatureService;
    }

    /**
     * GET /api/features (PUBLIC)
     */
    @GetMapping
    public ResponseEntity<List<AppFeatureDto>> getAllFeatures(
            @RequestParam(required = false) FeatureCategory category,
            @RequestParam(required = false) Boolean highlighted
    ) {
        return ResponseEntity.ok(appFeatureService.getFeatures(category, highlighted));
    }

    /**
     * GET /api/features/{id} (PUBLIC)
     */
    @GetMapping("/{id}")
    public ResponseEntity<AppFeatureDto> getFeatureById(@PathVariable Long id) {
        return ResponseEntity.ok(appFeatureService.getFeatureById(id));
    }

    /**
     * POST /api/features (DOAR ADMIN)
     */
    @PostMapping
    public ResponseEntity<AppFeatureDto> createFeature(@Valid @RequestBody CreateFeatureRequestDto request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(appFeatureService.createFeature(request));
    }

    /**
     * DELETE /api/features/{id} (DOAR ADMIN)
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteFeature(@PathVariable Long id) {
        appFeatureService.deleteFeature(id);
        return ResponseEntity.noContent().build();
    }
}
