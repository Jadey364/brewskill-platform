package edu.hcmute.brewskill.practice.service;

public class PracticeFailure extends RuntimeException {
    private final int status;
    private final String code;

    public PracticeFailure(int status, String code, String message) {
        super(message);
        this.status = status;
        this.code = code;
    }

    public int getStatus() {
        return status;
    }

    public String getCode() {
        return code;
    }
}
