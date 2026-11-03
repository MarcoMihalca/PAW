package ro.paw.cycling.service;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import ro.paw.cycling.domain.entity.AppFeature;
import ro.paw.cycling.domain.enums.FeatureCategory;
import ro.paw.cycling.dto.AppFeatureDto;
import ro.paw.cycling.repository.AppFeatureRepository;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class AppFeatureService {

    private final AppFeatureRepository appFeatureRepository;

    // Constructor-based Dependency Injection
    public AppFeatureService(AppFeatureRepository appFeatureRepository) {
        this.appFeatureRepository = appFeatureRepository;
    }

    public List<AppFeatureDto> getFeatures(FeatureCategory category, Boolean highlightedOnly) {
        List<AppFeature> features;

        if (category != null) {
            features = appFeatureRepository.findByCategoryOrderByDisplayOrderAsc(category);
        } else if (Boolean.TRUE.equals(highlightedOnly)) {
            features = appFeatureRepository.findByIsHighlightedTrueOrderByDisplayOrderAsc();
        } else {
            features = appFeatureRepository.findAllByOrderByDisplayOrderAsc();
        }

        return features.stream()
                .map(AppFeatureDto::fromEntity)
                .toList();
    }

    public AppFeatureDto getFeatureById(Long id) {
        return appFeatureRepository.findById(id)
                .map(AppFeatureDto::fromEntity)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Functionalitatea cu id=" + id + " nu a fost gasita."
                ));
    }
}
