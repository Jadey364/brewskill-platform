package edu.hcmute.brewskill.identity.dto;

import java.util.List;

public record AdministrativeAuditPage(
        List<AdministrativeAuditView> items,
        int page,
        int size,
        long totalElements,
        long totalPages) {}
