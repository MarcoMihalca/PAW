package ro.paw.cycling.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import ro.paw.cycling.domain.enums.ChallengeStatus;
import ro.paw.cycling.domain.enums.DifficultyLevel;
import ro.paw.cycling.dto.ChallengeEntryDto;
import ro.paw.cycling.dto.CyclingChallengeDto;
import ro.paw.cycling.service.CyclingChallengeService;
import ro.paw.cycling.web.form.CreateChallengeForm;
import ro.paw.cycling.web.form.CreateEntryForm;

import java.util.List;

@RestController
@RequestMapping("/api/challenges")
@Tag(name = "Cycling Challenges", description = "Provocări de ciclism și turele înregistrate de comunitate")
public class CyclingChallengeRestController {

    private final CyclingChallengeService challengeService;

    public CyclingChallengeRestController(CyclingChallengeService challengeService) {
        this.challengeService = challengeService;
    }

    @GetMapping
    @Operation(summary = "Listează provocările cu filtrare, sortare și paginare")
    public Page<CyclingChallengeDto> getChallenges(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) DifficultyLevel difficulty,
            @RequestParam(required = false) ChallengeStatus status,
            @RequestParam(defaultValue = "expiresAsc") String sort,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        int safePage = Math.max(0, page);
        int safeSize = Math.max(1, Math.min(size, 50));
        return challengeService.getChallengesPage(
                search, difficulty, status, sort, PageRequest.of(safePage, safeSize)
        );
    }

    @GetMapping("/{id}")
    @Operation(summary = "Returnează detaliile unei provocări după ID")
    public CyclingChallengeDto getChallengeById(@PathVariable Long id) {
        return challengeService.getChallengeById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Creează o provocare nouă de ciclism (doar ADMIN)")
    public CyclingChallengeDto createChallenge(@Valid @RequestBody CreateChallengeForm request) {
        return challengeService.createChallenge(request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Șterge o provocare de ciclism (doar ADMIN)")
    public void deleteChallenge(@PathVariable Long id) {
        challengeService.deleteChallenge(id);
    }

    @GetMapping("/{id}/entries")
    @Operation(summary = "Listează turele înregistrate la o provocare (USER / ADMIN)")
    public List<ChallengeEntryDto> getEntriesForChallenge(@PathVariable Long id) {
        return challengeService.getEntriesForChallenge(id);
    }

    @PostMapping("/{id}/entries")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Înregistrează o tură nouă la o provocare activă (USER / ADMIN)")
    public ChallengeEntryDto addEntryToChallenge(
            @PathVariable Long id,
            @Valid @RequestBody CreateEntryForm request
    ) {
        return challengeService.addEntryToChallenge(id, request);
    }
}
