package ro.paw.cycling.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import ro.paw.cycling.domain.enums.ChallengeStatus;
import ro.paw.cycling.domain.enums.DifficultyLevel;
import ro.paw.cycling.dto.ChallengeEntryDto;
import ro.paw.cycling.dto.CyclingChallengeDto;
import ro.paw.cycling.service.CyclingChallengeService;

import java.util.List;

@RestController
@RequestMapping("/api/challenges")
@CrossOrigin(origins = "*")
public class CyclingChallengeController {

    private final CyclingChallengeService challengeService;

    // Constructor-based Dependency Injection
    public CyclingChallengeController(CyclingChallengeService challengeService) {
        this.challengeService = challengeService;
    }

    /**
     * GET /api/challenges
     * Acopera:
     * - 3.a Afisare trasee/provocari
     * - 3.b Cautare si filtrare (?search=Transfagarasan&difficulty=PRO&status=ACTIVE)
     */
    @GetMapping
    public ResponseEntity<List<CyclingChallengeDto>> getAllChallenges(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) DifficultyLevel difficulty,
            @RequestParam(required = false) ChallengeStatus status
    ) {
        return ResponseEntity.ok(challengeService.getChallenges(search, difficulty, status));
    }

    /**
     * GET /api/challenges/{id}
     */
    @GetMapping("/{id}")
    public ResponseEntity<CyclingChallengeDto> getChallengeById(@PathVariable Long id) {
        return ResponseEntity.ok(challengeService.getChallengeById(id));
    }

    /**
     * GET /api/challenges/{id}/entries
     * Returneaza lista de ture / kilometri inregistrati de ciclisti la aceasta provocare.
     */
    @GetMapping("/{id}/entries")
    public ResponseEntity<List<ChallengeEntryDto>> getChallengeEntries(@PathVariable Long id) {
        return ResponseEntity.ok(challengeService.getEntriesForChallenge(id));
    }
}
