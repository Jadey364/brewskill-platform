package edu.hcmute.brewskill.certification.dao;

import edu.hcmute.brewskill.certification.dto.CertificateView;
import edu.hcmute.brewskill.certification.entity.Certificate;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface CertificateRepository extends JpaRepository<Certificate, Long> {

    @Query(
            value =
                    """
            SELECT c.id, c.barista_id, b.full_name AS baristaName, b.email AS baristaEmail,
                   c.issued_by_id, i.full_name AS issuedByName, c.issue_date, c.comments
            FROM certificates c
            JOIN users b ON c.barista_id = b.id
            JOIN users i ON c.issued_by_id = i.id
            ORDER BY c.issue_date DESC
            """,
            nativeQuery = true)
    List<CertificateView> findAllViews();

    @Query(
            value =
                    """
            SELECT c.id, c.barista_id, b.full_name AS baristaName, b.email AS baristaEmail,
                   c.issued_by_id, i.full_name AS issuedByName, c.issue_date, c.comments
            FROM certificates c
            JOIN users b ON c.barista_id = b.id
            JOIN users i ON c.issued_by_id = i.id
            WHERE c.id = ?1
            """,
            nativeQuery = true)
    CertificateView findViewById(Long id);
}
