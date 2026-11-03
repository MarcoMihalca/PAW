package ro.paw.cycling.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import ro.paw.cycling.domain.entity.ChallengeEntry;

import java.util.List;

@Repository
public interface ChallengeEntryRepository extends JpaRepository<ChallengeEntry, Long> {

    List<ChallengeEntry> findByChallengeIdOrderByCreatedAtDesc(Long challengeId);

    List<ChallengeEntry> findByUserIdOrderByCreatedAtDesc(Long userId);
}
