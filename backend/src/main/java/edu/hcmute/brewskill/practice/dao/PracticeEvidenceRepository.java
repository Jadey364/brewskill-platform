package edu.hcmute.brewskill.practice.dao;

import edu.hcmute.brewskill.practice.entity.PracticeEvidence;
import java.util.Collection;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface PracticeEvidenceRepository extends JpaRepository<PracticeEvidence, Long> {
    @Query(
            "SELECT e FROM PracticeEvidence e WHERE e.status = 'PENDING'"
                    + " ORDER BY e.submissionDate DESC")
    List<PracticeEvidence> findPendingEvidence();

    List<PracticeEvidence> findByBaristaIdAndStatusOrderByUpdatedDateDesc(
            Long baristaId, String status);

    List<PracticeEvidence> findByBaristaIdAndStatusInOrderBySubmissionDateDesc(
            Long baristaId, Collection<String> statuses);
}
