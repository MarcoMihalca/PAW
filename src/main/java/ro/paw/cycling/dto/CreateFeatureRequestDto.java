package ro.paw.cycling.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import ro.paw.cycling.domain.enums.FeatureCategory;

/**
 * DTO folosit de ADMIN pentru a adauga o functionalitate noua pe pagina de prezentare
 * a aplicatiei mobile (POST /api/features).
 */
public record CreateFeatureRequestDto(
        @NotBlank(message = "Titlul functionalitatii este obligatoriu")
        String title,

        @NotNull(message = "Categoria este obligatorie (NAVIGATION, TELEMETRY, COMMUNITY, SAFETY, RELEASE)")
        FeatureCategory category,

        @NotBlank(message = "Descrierea este obligatorie")
        String description,

        String iconName,

        @NotBlank(message = "Versiunea aplicatiei este obligatorie")
        String appVersion,

        Boolean isHighlighted,

        Integer displayOrder
) {
}
