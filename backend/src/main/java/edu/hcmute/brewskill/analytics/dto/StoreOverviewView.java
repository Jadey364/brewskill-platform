package edu.hcmute.brewskill.analytics.dto;

/**
 * Aggregate analytics across the actor's authorized scope; averageScore null when none assessed.
 */
public record StoreOverviewView(
        long baristaCount,
        long assessedBaristaCount,
        Double averageScore,
        long skillGapCount,
        double targetScore) {}
