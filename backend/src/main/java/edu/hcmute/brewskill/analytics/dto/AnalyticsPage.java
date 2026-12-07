package edu.hcmute.brewskill.analytics.dto;

import java.util.List;

public record AnalyticsPage<T>(
        List<T> items, int page, int size, long totalElements, int totalPages) {
    public AnalyticsPage {
        items = List.copyOf(items);
    }
}
