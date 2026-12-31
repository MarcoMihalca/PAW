package ro.paw.cycling.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import ro.paw.cycling.dto.AiChatRequestDto;
import ro.paw.cycling.dto.AiChatResponseDto;
import ro.paw.cycling.service.CyclingAiService;

@RestController
@RequestMapping("/api/ai")
@Tag(name = "AI Assistant", description = "Asistent AI VeloApp (Spring AI + Google Gemini), strict pe datele comunității")
public class AiChatRestController {

    private final CyclingAiService cyclingAiService;

    public AiChatRestController(CyclingAiService cyclingAiService) {
        this.cyclingAiService = cyclingAiService;
    }

    @PostMapping("/chat")
    @Operation(summary = "Trimite o întrebare către Asistentul AI despre provocări, cicliști, ture sau funcționalități VeloApp")
    public AiChatResponseDto chat(@Valid @RequestBody AiChatRequestDto request) {
        return cyclingAiService.ask(request.message());
    }
}
