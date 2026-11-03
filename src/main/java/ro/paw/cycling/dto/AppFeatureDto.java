package ro.paw.cycling.dto;

import ro.paw.cycling.domain.entity.AppFeature;
import ro.paw.cycling.domain.enums.FeatureCategory;

import java.time.LocalDateTime;

/**
 * DTO pentru functionalitatile de prezentare ale aplicatiei mobile de ciclism.
 */
public record AppFeatureDto(
        Long id,
        String title,
        FeatureCategory category,
        String description,
        String iconName,
        String appVersion,
        Boolean isHighlighted,
        Integer displayOrder,
        LocalDateTime createdAt
) {
    public static AppFeatureDto fromEntity(AppFeature feature) {
        return new AppFeatureDto(
                feature.getId(),
                feature.getTitle(),
                feature.getCategory(),
                feature.getDescription(),
                feature.getIconName(),
                feature.getAppVersion(),
                feature.getIsHighlighted(),
                feature.getDisplayOrder(),
                feature.getCreatedAt()
        );
    }
}
