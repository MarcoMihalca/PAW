package ro.paw.cycling.web;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import ro.paw.cycling.service.CyclingAiService;

@Controller
public class WebAssistantController {

    private final CyclingAiService cyclingAiService;

    public WebAssistantController(CyclingAiService cyclingAiService) {
        this.cyclingAiService = cyclingAiService;
    }

    @GetMapping("/assistant")
    public String assistantPage(Model model) {
        model.addAttribute("activePage", "assistant");
        model.addAttribute("aiConfigured", cyclingAiService.isAiConfigured());
        return "assistant";
    }
}
