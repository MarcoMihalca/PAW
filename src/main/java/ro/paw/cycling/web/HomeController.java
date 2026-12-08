package ro.paw.cycling.web;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import ro.paw.cycling.domain.enums.ChallengeStatus;
import ro.paw.cycling.domain.enums.FeatureCategory;
import ro.paw.cycling.dto.AppFeatureDto;
import ro.paw.cycling.dto.CyclingChallengeDto;
import ro.paw.cycling.service.AppFeatureService;
import ro.paw.cycling.service.CyclingChallengeService;

import java.math.BigDecimal;
import java.util.List;

@Controller
public class HomeController {

    private final AppFeatureService appFeatureService;
    private final CyclingChallengeService challengeService;

    public HomeController(
            AppFeatureService appFeatureService,
            CyclingChallengeService challengeService
    ) {
        this.appFeatureService = appFeatureService;
        this.challengeService = challengeService;
    }

    @GetMapping("/")
    public String home(
            @RequestParam(required = false) FeatureCategory category,
            Model model
    ) {
        List<AppFeatureDto> features = appFeatureService.getFeatures(category, null);
        List<CyclingChallengeDto> allChallenges = challengeService.getChallenges(null, null, null);

        long activeCount = allChallenges.stream()
                .filter(c -> c.status() == ChallengeStatus.ACTIVE)
                .count();

        BigDecimal totalKm = allChallenges.stream()
                .map(c -> c.currentTotalKm() != null ? c.currentTotalKm() : BigDecimal.ZERO)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        int totalParticipants = allChallenges.stream()
                .mapToInt(c -> c.participantsCount() != null ? c.participantsCount() : 0)
                .sum();

        model.addAttribute("activePage", "home");
        model.addAttribute("features", features);
        model.addAttribute("categories", FeatureCategory.values());
        model.addAttribute("selectedCategory", category);
        model.addAttribute("activeChallengesCount", activeCount);
        model.addAttribute("totalChallengesCount", allChallenges.size());
        model.addAttribute("totalLoggedKm", totalKm);
        model.addAttribute("totalParticipants", totalParticipants);
        model.addAttribute("featuredChallenges", allChallenges.stream().limit(3).toList());

        return "home";
    }
}
