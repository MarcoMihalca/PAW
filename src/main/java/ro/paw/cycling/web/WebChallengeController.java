package ro.paw.cycling.web;

import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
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
            @RequestParam(defaultValue = "expiresAsc") String sort,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "3") int size,
            Model model
    ) {
        int safePage = Math.max(0, page);
        int safeSize = Math.max(1, Math.min(size, 24));
        Page<CyclingChallengeDto> challengesPage = challengeService.getChallengesPage(
                search, difficulty, status, sort, PageRequest.of(safePage, safeSize)
        );

        model.addAttribute("activePage", "challenges");
        model.addAttribute("challenges", challengesPage.getContent());
        model.addAttribute("challengesPage", challengesPage);
        model.addAttribute("difficulties", DifficultyLevel.values());
        model.addAttribute("statuses", ChallengeStatus.values());
        model.addAttribute("search", search != null ? search : "");
        model.addAttribute("selectedDifficulty", difficulty);
        model.addAttribute("selectedStatus", status);
        model.addAttribute("selectedSort", sort);
        model.addAttribute("currentPage", challengesPage.getNumber());
        model.addAttribute("pageSize", safeSize);
        model.addAttribute("totalPages", challengesPage.getTotalPages());
        model.addAttribute("totalElements", challengesPage.getTotalElements());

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
