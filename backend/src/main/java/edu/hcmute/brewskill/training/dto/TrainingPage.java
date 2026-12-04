package edu.hcmute.brewskill.training.dto;

import java.util.List;

public record TrainingPage<T>(
        List<T> items, int page, int size, long totalElements, int totalPages) {
    public TrainingPage {
        items = List.copyOf(items);
    }
}
