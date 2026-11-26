package edu.hcmute.brewskill.competency.service;

public class CompetencyFailure extends RuntimeException {
    private final int status;
    private final String code;

    public CompetencyFailure(int status, String code, String message) {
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
