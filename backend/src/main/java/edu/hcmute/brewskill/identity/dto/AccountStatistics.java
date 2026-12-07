package edu.hcmute.brewskill.identity.dto;

public record AccountStatistics(
        long totalUsers,
        long activeUsers,
        long lockedUsers,
        long inactiveUsers,
        java.util.Map<String, Long> usersByRole) {
    public AccountStatistics(long totalUsers, long activeUsers, long lockedUsers) {
        this(
                totalUsers,
                activeUsers,
                lockedUsers,
                totalUsers - activeUsers - lockedUsers,
                java.util.Map.of());
    }
}
