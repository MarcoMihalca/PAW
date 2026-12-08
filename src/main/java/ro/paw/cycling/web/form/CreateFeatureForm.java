package ro.paw.cycling.web.form;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import ro.paw.cycling.domain.enums.FeatureCategory;
import ro.paw.cycling.dto.CreateFeatureRequestDto;

public class CreateFeatureForm {

    @NotBlank(message = "Titlul funcționalității este obligatoriu")
    private String title;

    @NotNull(message = "Categoria este obligatorie")
    private FeatureCategory category = FeatureCategory.TELEMETRY;

    @NotBlank(message = "Descrierea este obligatorie")
    private String description;

    private String iconName = "bike";

    @NotBlank(message = "Versiunea aplicației este obligatorie")
    private String appVersion = "v2.4.0";

    private Boolean isHighlighted = false;

    private Integer displayOrder = 0;

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public FeatureCategory getCategory() { return category; }
    public void setCategory(FeatureCategory category) { this.category = category; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getIconName() { return iconName; }
    public void setIconName(String iconName) { this.iconName = iconName; }

    public String getAppVersion() { return appVersion; }
    public void setAppVersion(String appVersion) { this.appVersion = appVersion; }

    public Boolean getIsHighlighted() { return isHighlighted; }
    public void setIsHighlighted(Boolean isHighlighted) { this.isHighlighted = isHighlighted; }

    public Integer getDisplayOrder() { return displayOrder; }
    public void setDisplayOrder(Integer displayOrder) { this.displayOrder = displayOrder; }

    public CreateFeatureRequestDto toDto() {
        return new CreateFeatureRequestDto(
                title,
                category,
                description,
                iconName,
                appVersion,
                isHighlighted,
                displayOrder
        );
    }
}
