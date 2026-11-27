package edu.hcmute.brewskill.identity.dto;

import java.util.List;

public record UserDirectory(
        List<UserAccountView> items, int page, int size, long totalElements, int totalPages) {}
