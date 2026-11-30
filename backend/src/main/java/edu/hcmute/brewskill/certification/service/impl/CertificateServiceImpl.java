package edu.hcmute.brewskill.certification.service.impl;

import edu.hcmute.brewskill.certification.dao.CertificateRepository;
import edu.hcmute.brewskill.certification.dto.*;
import edu.hcmute.brewskill.certification.entity.Certificate;
import edu.hcmute.brewskill.certification.service.*;
import edu.hcmute.brewskill.identity.domain.Role;
import edu.hcmute.brewskill.identity.service.CurrentIdentityFacade;
import java.time.Instant;
import java.util.List;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.*;

@Service
@Transactional
public class CertificateServiceImpl implements CertificateService {
    // Threshold can be moved to application.yml later if needed
    private static final double CERTIFICATION_THRESHOLD = 80.0;

    private final CertificateRepository certificates;
    private final JdbcTemplate jdbc;
    private final CurrentIdentityFacade identities;

    public CertificateServiceImpl(
            CertificateRepository certificates,
            JdbcTemplate jdbc,
            CurrentIdentityFacade identities) {
        this.certificates = certificates;
        this.jdbc = jdbc;
        this.identities = identities;
    }

    private void requireManagerOrTrainer() {
        var roles = identities.requireCurrentIdentity().activeRoles();
        if (!roles.contains(Role.TRAINER) && !roles.contains(Role.MANAGER))
            throw new CertificateFailure(403, "FORBIDDEN", "Access is denied.");
    }

    @Override
    @Transactional(readOnly = true)
    public List<EligibleBaristaView> listEligibleBaristas() {
        requireManagerOrTrainer();
        String sql =
                """
                SELECT u.id, u.full_name, u.email, a.competency_score
                FROM users u
                JOIN analytics a ON u.id = a.user_id
                JOIN user_roles ur ON u.id = ur.user_id
                WHERE a.competency_score >= ? AND ur.role = 'BARISTA'
                ORDER BY u.full_name
                """;
        return jdbc.query(
                sql,
                (rs, rowNum) ->
                        new EligibleBaristaView(
                                rs.getLong("id"),
                                rs.getString("full_name"),
                                rs.getString("email"),
                                rs.getDouble("competency_score")),
                CERTIFICATION_THRESHOLD);
    }

    @Override
    @Transactional(readOnly = true)
    public List<CertificateView> listCertificates() {
        requireManagerOrTrainer();
        return certificates.findAllViews();
    }

    @Override
    public CertificateView issueCertificate(Long issuerId, IssueCertificateRequest request) {
        requireManagerOrTrainer();

        Double score;
        try {
            score =
                    jdbc.queryForObject(
                            "SELECT competency_score FROM analytics WHERE user_id = ?",
                            Double.class,
                            request.baristaId());
        } catch (org.springframework.dao.EmptyResultDataAccessException e) {
            throw new CertificateFailure(
                    400,
                    "NOT_ELIGIBLE",
                    "This Barista has not yet met the required competency thresholds for certification.");
        }

        if (score == null || score < CERTIFICATION_THRESHOLD) {
            throw new CertificateFailure(
                    400,
                    "NOT_ELIGIBLE",
                    "This Barista has not yet met the required competency thresholds for certification.");
        }

        Certificate cert =
                new Certificate(request.baristaId(), issuerId, Instant.now(), request.comments());
        certificates.saveAndFlush(cert);

        return certificates.findViewById(cert.getId());
    }
}
