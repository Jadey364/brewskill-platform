package edu.hcmute.brewskill.identity.service;

public class RateLimitFailure extends AuthenticationFailure {
    private final long retryAfterSeconds;

    public RateLimitFailure(long retryAfterSeconds) {
        super(429, "RATE_LIMITED", "Too many requests. Please wait before trying again.");
        this.retryAfterSeconds = Math.max(1, retryAfterSeconds);
    }

    public long retryAfterSeconds() {
        return retryAfterSeconds;
    }
}
