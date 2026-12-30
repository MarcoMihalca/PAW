package ro.paw.cycling.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import ro.paw.cycling.domain.enums.FeatureCategory;
import ro.paw.cycling.dto.AppFeatureDto;
import ro.paw.cycling.service.AppFeatureService;
import ro.paw.cycling.web.form.CreateFeatureForm;

import java.util.List;

@RestController
@RequestMapping("/api/features")
@Tag(name = "App Features", description = "Catalogul funcționalităților aplicației mobile VeloApp")
public class AppFeatureRestController {

    private final AppFeatureService appFeatureService;

    public AppFeatureRestController(AppFeatureService appFeatureService) {
        this.appFeatureService = appFeatureService;
    }

    @GetMapping
    @Operation(summary = "Listează funcționalitățile aplicației (filtrare opțională după categorie sau recomandate)")
    public List<AppFeatureDto> getFeatures(
            @RequestParam(required = false) FeatureCategory category,
            @RequestParam(required = false) Boolean highlightedOnly
    ) {
        return appFeatureService.getFeatures(category, highlightedOnly);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Returnează o funcționalitate după ID")
    public AppFeatureDto getFeatureById(@PathVariable Long id) {
        return appFeatureService.getFeatureById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Adaugă o funcționalitate nouă (doar ADMIN)")
    public AppFeatureDto createFeature(@Valid @RequestBody CreateFeatureForm request) {
        return appFeatureService.createFeature(request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Șterge o funcționalitate (doar ADMIN)")
    public void deleteFeature(@PathVariable Long id) {
        appFeatureService.deleteFeature(id);
    }
}
