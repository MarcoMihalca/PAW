package ro.paw.cycling.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import ro.paw.cycling.domain.entity.CyclingChallenge;
import ro.paw.cycling.domain.enums.ChallengeStatus;
import ro.paw.cycling.domain.enums.DifficultyLevel;

import java.util.List;

@Repository
public interface CyclingChallengeRepository extends JpaRepository<CyclingChallenge, Long> {

    List<CyclingChallenge> findByStatusOrderByExpiresAtAsc(ChallengeStatus status);

    List<CyclingChallenge> findByDifficultyOrderByExpiresAtAsc(DifficultyLevel difficulty);

    List<CyclingChallenge> findByTitleContainingIgnoreCaseOrLocationContainingIgnoreCase(String title, String location);
}
