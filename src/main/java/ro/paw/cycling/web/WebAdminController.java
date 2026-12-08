package ro.paw.cycling.web;

import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import ro.paw.cycling.domain.enums.DifficultyLevel;
import ro.paw.cycling.domain.enums.FeatureCategory;
import ro.paw.cycling.service.AppFeatureService;
import ro.paw.cycling.service.CyclingChallengeService;
import ro.paw.cycling.service.UserService;
import ro.paw.cycling.web.form.CreateChallengeForm;
import ro.paw.cycling.web.form.CreateFeatureForm;

@Controller
@RequestMapping("/admin")
public class WebAdminController {

    private final CyclingChallengeService challengeService;
    private final AppFeatureService appFeatureService;
    private final UserService userService;

    public WebAdminController(
            CyclingChallengeService challengeService,
            AppFeatureService appFeatureService,
            UserService userService
    ) {
        this.challengeService = challengeService;
        this.appFeatureService = appFeatureService;
        this.userService = userService;
    }

    @GetMapping
    public String adminDashboard(Model model) {
        populateAdminModel(model);
        if (!model.containsAttribute("challengeForm")) {
            model.addAttribute("challengeForm", new CreateChallengeForm());
        }
        if (!model.containsAttribute("featureForm")) {
            model.addAttribute("featureForm", new CreateFeatureForm());
        }
        return "admin";
    }

    @PostMapping("/challenges")
    public String createChallenge(
            @Valid @ModelAttribute("challengeForm") CreateChallengeForm challengeForm,
            BindingResult bindingResult,
            Model model,
            RedirectAttributes redirectAttributes
    ) {
        if (bindingResult.hasErrors()) {
            populateAdminModel(model);
            model.addAttribute("featureForm", new CreateFeatureForm());
            return "admin";
        }

        try {
            challengeService.createChallenge(challengeForm.toDto());
            redirectAttributes.addFlashAttribute("successMessage", "Provocarea de ciclism a fost creată!");
        } catch (ResponseStatusException ex) {
            redirectAttributes.addFlashAttribute("errorMessage",
                    ex.getReason() != null ? ex.getReason() : "Nu s-a putut crea provocarea.");
        }
        return "redirect:/admin";
    }

    @PostMapping("/challenges/{id}/delete")
    public String deleteChallenge(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            challengeService.deleteChallenge(id);
            redirectAttributes.addFlashAttribute("successMessage", "Provocarea #" + id + " a fost ștearsă.");
        } catch (ResponseStatusException ex) {
            redirectAttributes.addFlashAttribute("errorMessage",
                    ex.getReason() != null ? ex.getReason() : "Nu s-a putut șterge provocarea.");
        }
        return "redirect:/admin";
    }

    @PostMapping("/features")
    public String createFeature(
            @Valid @ModelAttribute("featureForm") CreateFeatureForm featureForm,
            BindingResult bindingResult,
            Model model,
            RedirectAttributes redirectAttributes
    ) {
        if (bindingResult.hasErrors()) {
            populateAdminModel(model);
            model.addAttribute("challengeForm", new CreateChallengeForm());
            return "admin";
        }

        try {
            appFeatureService.createFeature(featureForm.toDto());
            redirectAttributes.addFlashAttribute("successMessage", "Funcționalitatea a fost adăugată!");
        } catch (ResponseStatusException ex) {
            redirectAttributes.addFlashAttribute("errorMessage",
                    ex.getReason() != null ? ex.getReason() : "Nu s-a putut adăuga funcționalitatea.");
        }
        return "redirect:/admin";
    }

    @PostMapping("/features/{id}/delete")
    public String deleteFeature(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            appFeatureService.deleteFeature(id);
            redirectAttributes.addFlashAttribute("successMessage", "Funcționalitatea #" + id + " a fost ștearsă.");
        } catch (ResponseStatusException ex) {
            redirectAttributes.addFlashAttribute("errorMessage",
                    ex.getReason() != null ? ex.getReason() : "Nu s-a putut șterge funcționalitatea.");
        }
        return "redirect:/admin";
    }

    private void populateAdminModel(Model model) {
        model.addAttribute("activePage", "admin");
        model.addAttribute("challenges", challengeService.getChallenges(null, null, null));
        model.addAttribute("features", appFeatureService.getFeatures(null, null));
        model.addAttribute("users", userService.getAllUsers());
        model.addAttribute("difficulties", DifficultyLevel.values());
        model.addAttribute("categories", FeatureCategory.values());
    }
}
