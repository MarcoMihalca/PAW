package ro.paw.cycling.web;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import ro.paw.cycling.domain.enums.FeatureCategory;
import ro.paw.cycling.dto.AppFeatureDto;
import ro.paw.cycling.dto.CommunityStatsDto;
import ro.paw.cycling.dto.CyclingChallengeDto;
import ro.paw.cycling.service.AppFeatureService;
import ro.paw.cycling.service.CommunityStatsService;
import ro.paw.cycling.service.CyclingChallengeService;

import java.util.List;

@Controller
public class HomeController {

    private final AppFeatureService appFeatureService;
    private final CyclingChallengeService challengeService;
    private final CommunityStatsService communityStatsService;

    public HomeController(
            AppFeatureService appFeatureService,
            CyclingChallengeService challengeService,
            CommunityStatsService communityStatsService
    ) {
        this.appFeatureService = appFeatureService;
        this.challengeService = challengeService;
        this.communityStatsService = communityStatsService;
    }

    @GetMapping("/")
    public String home(
            @RequestParam(required = false) FeatureCategory category,
            Model model
    ) {
        List<AppFeatureDto> features = appFeatureService.getFeatures(category, null);
        List<CyclingChallengeDto> allChallenges = challengeService.getChallenges(null, null, null);
        CommunityStatsDto stats = communityStatsService.getStats();

        model.addAttribute("activePage", "home");
        model.addAttribute("features", features);
        model.addAttribute("categories", FeatureCategory.values());
        model.addAttribute("selectedCategory", category);
        model.addAttribute("activeChallengesCount", stats.activeChallengesCount());
        model.addAttribute("totalChallengesCount", stats.totalChallengesCount());
        model.addAttribute("totalLoggedKm", stats.totalLoggedKm());
        model.addAttribute("totalParticipants", stats.totalParticipants());
        model.addAttribute("featuredChallenges", allChallenges.stream().limit(3).toList());

        return "home";
    }
}
