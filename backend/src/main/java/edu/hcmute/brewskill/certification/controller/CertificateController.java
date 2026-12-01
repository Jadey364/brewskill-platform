package edu.hcmute.brewskill.certification.controller;

import edu.hcmute.brewskill.certification.dto.*;
import edu.hcmute.brewskill.certification.service.CertificateService;
import edu.hcmute.brewskill.common.response.ApiResponse;
import edu.hcmute.brewskill.identity.service.CurrentIdentityFacade;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/certificates")
public class CertificateController {
    private final CertificateService certificates;
    private final CurrentIdentityFacade identities;

    public CertificateController(
            CertificateService certificates, CurrentIdentityFacade identities) {
        this.certificates = certificates;
        this.identities = identities;
    }

    @GetMapping("/eligible")
    public ApiResponse<List<EligibleBaristaView>> eligible() {
        return ApiResponse.success(certificates.listEligibleBaristas());
    }

    @GetMapping
    public ApiResponse<List<CertificateView>> list() {
        return ApiResponse.success(certificates.listCertificates());
    }

    @PostMapping("/issue")
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<CertificateView> issue(@Valid @RequestBody IssueCertificateRequest request) {
        Long issuerId = identities.requireCurrentIdentity().userId();
        return ApiResponse.success(certificates.issueCertificate(issuerId, request));
    }
}
