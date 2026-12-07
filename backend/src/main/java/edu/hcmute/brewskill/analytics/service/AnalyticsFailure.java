package edu.hcmute.brewskill.analytics.service;

public class AnalyticsFailure extends RuntimeException {
    private final int status;
    private final String code;

    public AnalyticsFailure(int status, String code, String message) {
        super(message);
        this.status = status;
        this.code = code;
    }

    public int status() {
        return status;
    }

    public String code() {
        return code;
    }
}
