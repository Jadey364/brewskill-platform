package edu.hcmute.brewskill.practice.dao;

import edu.hcmute.brewskill.practice.entity.PracticeEvidence;
import java.util.Collection;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface PracticeEvidenceRepository extends JpaRepository<PracticeEvidence, Long> {

    @Query(
            "SELECT e FROM PracticeEvidence e WHERE e.status='PENDING' AND (e.programId IS NULL OR e.programId IN :programIds) ORDER BY e.submissionDate DESC,e.id DESC")
    List<PracticeEvidence> scopedPendingEvidence(java.util.Collection<Long> programIds);

    @org.springframework.data.jpa.repository.Lock(
            jakarta.persistence.LockModeType.PESSIMISTIC_WRITE)
    @org.springframework.data.jpa.repository.QueryHints(
            @jakarta.persistence.QueryHint(name = "jakarta.persistence.lock.timeout", value = "0"))
    @Query("select e from PracticeEvidence e where e.id=:id")
    java.util.Optional<PracticeEvidence> lockForMutation(Long id);

    List<PracticeEvidence> findByBaristaIdAndStatusOrderByUpdatedDateDesc(
            Long baristaId, String status);

    List<PracticeEvidence> findByBaristaIdAndStatusInOrderBySubmissionDateDesc(
            Long baristaId, Collection<String> statuses);
}
