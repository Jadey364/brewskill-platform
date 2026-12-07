package edu.hcmute.brewskill.training.dao;

import edu.hcmute.brewskill.training.dto.AssignmentNoticeView;
import edu.hcmute.brewskill.training.entity.AssignmentNotice;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface AssignmentNoticeRepository extends JpaRepository<AssignmentNotice, Long> {
    @Query(
            value =
                    """
            select new edu.hcmute.brewskill.training.dto.AssignmentNoticeView(n.id,p.id,p.name,n.targetDate,n.activationVersion,n.createdAt,
            case when p.status<>'DRAFT' and e.removedAt is null and n.activationVersion=e.activationVersion then true else false end,n.eventType)
            from AssignmentNotice n join ProgramEnrollment e on e.id=n.enrollmentId join e.program p
            where n.recipientId=:recipientId order by n.createdAt desc,n.id desc
            """,
            countQuery = "select count(n) from AssignmentNotice n where n.recipientId=:recipientId")
    Page<AssignmentNoticeView> recipientPage(Long recipientId, Pageable page);

    List<AssignmentNotice> findByRecipientIdOrderByCreatedAtDescIdDesc(
            Long recipientId, Pageable page);
}
