package edu.hcmute.brewskill.certification.service;

import edu.hcmute.brewskill.certification.dto.*;
import java.util.List;

public interface CertificateService {
    List<EligibleBaristaView> listEligibleBaristas();

    List<CertificateView> listCertificates();

    CertificateView issueCertificate(Long issuerId, IssueCertificateRequest request);
}
