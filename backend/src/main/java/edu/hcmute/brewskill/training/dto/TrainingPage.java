package edu.hcmute.brewskill.training.dto;

import java.util.List;

public record TrainingPage<T>(
        List<T> items,
        int page,
        int size,
        long totalElements,
        int totalPages,
        @com.fasterxml.jackson.annotation.JsonInclude(
                        com.fasterxml.jackson.annotation.JsonInclude.Include.NON_NULL)
                ProgramStatistics statistics) {
    public TrainingPage(List<T> items, int page, int size, long totalElements, int totalPages) {
        this(items, page, size, totalElements, totalPages, null);
    }

    public TrainingPage {
        items = List.copyOf(items);
    }
}
