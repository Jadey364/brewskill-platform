package edu.hcmute.brewskill.identity.dto;

import java.util.List;

public record TrainingIdentityPage(
        List<TrainingIdentityRef> items, int page, int size, long totalElements, int totalPages) {
    public TrainingIdentityPage {
        items = List.copyOf(items);
    }
}
