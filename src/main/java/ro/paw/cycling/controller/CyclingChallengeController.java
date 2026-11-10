package ro.paw.cycling.controller;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import ro.paw.cycling.domain.enums.ChallengeStatus;
import ro.paw.cycling.domain.enums.DifficultyLevel;
import ro.paw.cycling.dto.ChallengeEntryDto;
import ro.paw.cycling.dto.CreateChallengeRequestDto;
import ro.paw.cycling.dto.CreateEntryRequestDto;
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
     * GET /api/challenges (PUBLIC)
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
     * GET /api/challenges/{id} (PUBLIC)
     */
    @GetMapping("/{id}")
    public ResponseEntity<CyclingChallengeDto> getChallengeById(@PathVariable Long id) {
        return ResponseEntity.ok(challengeService.getChallengeById(id));
    }

    /**
     * GET /api/challenges/{id}/entries (DOAR UTILIZATORI LOGATI - USER sau ADMIN)
     */
    @GetMapping("/{id}/entries")
    public ResponseEntity<List<ChallengeEntryDto>> getChallengeEntries(@PathVariable Long id) {
        return ResponseEntity.ok(challengeService.getEntriesForChallenge(id));
    }

    /**
     * POST /api/challenges/{id}/entries (DOAR UTILIZATORI LOGATI - USER sau ADMIN)
     * Permite unui ciclist autentificat sa inregistreze kilometri la o provocare activa.
     */
    @PostMapping("/{id}/entries")
    public ResponseEntity<ChallengeEntryDto> addChallengeEntry(
            @PathVariable Long id,
            @Valid @RequestBody CreateEntryRequestDto request
    ) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(challengeService.addEntryToChallenge(id, request));
    }

    /**
     * POST /api/challenges (DOAR ADMIN)
     * Creeaza o provocare noua de ciclism.
     */
    @PostMapping
    public ResponseEntity<CyclingChallengeDto> createChallenge(
            @Valid @RequestBody CreateChallengeRequestDto request
    ) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(challengeService.createChallenge(request));
    }

    /**
     * DELETE /api/challenges/{id} (DOAR ADMIN)
     * Sterge o provocare de ciclism.
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteChallenge(@PathVariable Long id) {
        challengeService.deleteChallenge(id);
        return ResponseEntity.noContent().build();
    }
}
