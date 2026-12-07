package edu.hcmute.brewskill.identity.mail;

public interface IdentityEmailSender {
    void send(String recipient, String otp, String purpose);
}
