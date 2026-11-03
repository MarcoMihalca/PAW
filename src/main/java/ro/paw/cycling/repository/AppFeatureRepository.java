package ro.paw.cycling.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import ro.paw.cycling.domain.entity.AppFeature;
import ro.paw.cycling.domain.enums.FeatureCategory;

import java.util.List;

@Repository
public interface AppFeatureRepository extends JpaRepository<AppFeature, Long> {

    List<AppFeature> findAllByOrderByDisplayOrderAsc();

    List<AppFeature> findByCategoryOrderByDisplayOrderAsc(FeatureCategory category);

    List<AppFeature> findByIsHighlightedTrueOrderByDisplayOrderAsc();
}
