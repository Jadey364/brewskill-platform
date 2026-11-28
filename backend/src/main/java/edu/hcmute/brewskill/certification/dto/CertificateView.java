package edu.hcmute.brewskill.certification.dto;

import java.time.Instant;

public record CertificateView(
        Long id,
        Long baristaId,
        String baristaName,
        String baristaEmail,
        Long issuedById,
        String issuedByName,
        Instant issueDate,
        String comments) {
}