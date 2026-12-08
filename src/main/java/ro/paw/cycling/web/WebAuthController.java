package ro.paw.cycling.web;

import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import ro.paw.cycling.service.UserService;
import ro.paw.cycling.web.form.RegisterForm;

@Controller
public class WebAuthController {

    private final UserService userService;

    public WebAuthController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/login")
    public String loginPage(Model model) {
        model.addAttribute("activePage", "login");
        return "login";
    }

    @GetMapping("/register")
    public String registerPage(Model model) {
        model.addAttribute("activePage", "register");
        if (!model.containsAttribute("registerForm")) {
            model.addAttribute("registerForm", new RegisterForm());
        }
        return "register";
    }

    @PostMapping("/register")
    public String registerSubmit(
            @Valid @ModelAttribute("registerForm") RegisterForm registerForm,
            BindingResult bindingResult,
            Model model,
            RedirectAttributes redirectAttributes
    ) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("activePage", "register");
            return "register";
        }

        try {
            userService.registerUser(registerForm.toDto());
            redirectAttributes.addFlashAttribute(
                    "successMessage",
                    "Contul a fost creat cu succes! Te poți autentifica acum."
            );
            return "redirect:/login";
        } catch (ResponseStatusException ex) {
            model.addAttribute("activePage", "register");
            model.addAttribute("errorMessage",
                    ex.getReason() != null ? ex.getReason() : "Nu s-a putut crea contul.");
            return "register";
        }
    }
}
