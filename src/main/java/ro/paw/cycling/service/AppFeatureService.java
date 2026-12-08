package ro.paw.cycling.service;

import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import ro.paw.cycling.domain.entity.AppFeature;
import ro.paw.cycling.domain.enums.FeatureCategory;
import ro.paw.cycling.dto.AppFeatureDto;
import ro.paw.cycling.repository.AppFeatureRepository;
import ro.paw.cycling.web.form.CreateFeatureForm;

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

    /**
     * Doar ADMIN poate adauga o functionalitate noua a aplicatiei mobile.
     */
    @Transactional
    @PreAuthorize("hasRole('ADMIN')")
    public AppFeatureDto createFeature(CreateFeatureForm request) {
        AppFeature feature = new AppFeature();
        feature.setTitle(request.getTitle().trim());
        feature.setCategory(request.getCategory());
        feature.setDescription(request.getDescription().trim());
        feature.setIconName(request.getIconName() != null ? request.getIconName().trim() : "bike");
        feature.setAppVersion(request.getAppVersion().trim());
        feature.setIsHighlighted(Boolean.TRUE.equals(request.getIsHighlighted()));
        feature.setDisplayOrder(request.getDisplayOrder() != null ? request.getDisplayOrder() : 0);

        return AppFeatureDto.fromEntity(appFeatureRepository.save(feature));
    }

    /**
     * Doar ADMIN poate sterge o functionalitate.
     */
    @Transactional
    @PreAuthorize("hasRole('ADMIN')")
    public void deleteFeature(Long id) {
        if (!appFeatureRepository.existsById(id)) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Functionalitatea cu id=" + id + " nu exista."
            );
        }
        appFeatureRepository.deleteById(id);
    }
}
