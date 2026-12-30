package ro.paw.cycling.web;

import jakarta.validation.Valid;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import ro.paw.cycling.domain.enums.ChallengeStatus;
import ro.paw.cycling.domain.enums.DifficultyLevel;
import ro.paw.cycling.dto.ChallengeEntryDto;
import ro.paw.cycling.dto.CyclingChallengeDto;
import ro.paw.cycling.service.CyclingChallengeService;
import ro.paw.cycling.web.form.CreateEntryForm;

import java.util.List;

@Controller
@RequestMapping("/challenges")
public class WebChallengeController {

    private final CyclingChallengeService challengeService;

    public WebChallengeController(CyclingChallengeService challengeService) {
        this.challengeService = challengeService;
    }

    @GetMapping
    public String listChallenges(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) DifficultyLevel difficulty,
            @RequestParam(required = false) ChallengeStatus status,
            Model model
    ) {
        List<CyclingChallengeDto> challenges = challengeService.getChallenges(search, difficulty, status);

        model.addAttribute("activePage", "challenges");
        model.addAttribute("challenges", challenges);
        model.addAttribute("difficulties", DifficultyLevel.values());
        model.addAttribute("statuses", ChallengeStatus.values());
        model.addAttribute("search", search != null ? search : "");
        model.addAttribute("selectedDifficulty", difficulty);
        model.addAttribute("selectedStatus", status);

        return "challenges";
    }

    @GetMapping("/{id}")
    public String challengeDetail(
            @PathVariable Long id,
            Authentication authentication,
            Model model
    ) {
        CyclingChallengeDto challenge = challengeService.getChallengeById(id);
        boolean isAuthenticated = authentication != null
                && authentication.isAuthenticated()
                && !(authentication instanceof AnonymousAuthenticationToken);

        List<ChallengeEntryDto> entries = isAuthenticated
                ? challengeService.getEntriesForChallenge(id)
                : List.of();

        model.addAttribute("activePage", "challenges");
        model.addAttribute("challenge", challenge);
        model.addAttribute("progressPercent", challenge.progressPercent());
        model.addAttribute("entries", entries);
        model.addAttribute("isAuthenticated", isAuthenticated);
        if (!model.containsAttribute("entryForm")) {
            model.addAttribute("entryForm", new CreateEntryForm());
        }

        return "challenge-detail";
    }

    @PostMapping("/{id}/entries")
    public String addEntry(
            @PathVariable Long id,
            @Valid @ModelAttribute("entryForm") CreateEntryForm entryForm,
            BindingResult bindingResult,
            Authentication authentication,
            Model model,
            RedirectAttributes redirectAttributes
    ) {
        if (bindingResult.hasErrors()) {
            CyclingChallengeDto challenge = challengeService.getChallengeById(id);
            model.addAttribute("activePage", "challenges");
            model.addAttribute("challenge", challenge);
            model.addAttribute("progressPercent", challenge.progressPercent());
            model.addAttribute("entries", challengeService.getEntriesForChallenge(id));
            model.addAttribute("isAuthenticated", true);
            return "challenge-detail";
        }

        try {
            challengeService.addEntryToChallenge(id, entryForm);
            redirectAttributes.addFlashAttribute("successMessage", "Tura a fost înregistrată cu succes!");
        } catch (ResponseStatusException ex) {
            redirectAttributes.addFlashAttribute("errorMessage",
                    ex.getReason() != null ? ex.getReason() : "Nu s-a putut înregistra tura.");
        }

        return "redirect:/challenges/" + id;
    }
}
