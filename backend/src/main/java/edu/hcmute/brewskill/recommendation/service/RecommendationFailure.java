package edu.hcmute.brewskill.recommendation.service;

public class RecommendationFailure extends RuntimeException {
    private final int status;
    private final String code;

    public RecommendationFailure(int status, String code, String message) {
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
