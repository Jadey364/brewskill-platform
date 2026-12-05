package edu.hcmute.brewskill.identity.mail;

import edu.hcmute.brewskill.identity.config.AccountSecurityProperties;
import edu.hcmute.brewskill.identity.service.AuthenticationFailure;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Component;

@Component
public class SmtpIdentityEmailSender implements IdentityEmailSender {
    private final ObjectProvider<JavaMailSender> senders;
    private final AccountSecurityProperties properties;

    public SmtpIdentityEmailSender(
            ObjectProvider<JavaMailSender> senders, AccountSecurityProperties properties) {
        this.senders = senders;
        this.properties = properties;
    }

    @Override
    public void send(String recipient, String otp, String purpose) {
        try {
            JavaMailSender sender = senders.getIfAvailable();
            if (!properties.emailEnabled() || sender == null) throw new IllegalStateException();
            SimpleMailMessage mail = new SimpleMailMessage();
            mail.setFrom(properties.mailFrom());
            mail.setTo(recipient);
            mail.setSubject(
                    "PASSWORD_RESET".equals(purpose)
                            ? "Reset your BrewSkill password"
                            : "Verify your BrewSkill email");
            mail.setText(
                    "Your BrewSkill verification code is: "
                            + otp
                            + "\n\nIt expires in "
                            + properties.otpTtl().toMinutes()
                            + " minutes. Never share this code. If you did not request it, ignore this email.");
            sender.send(mail);
        } catch (RuntimeException error) {
            throw new AuthenticationFailure(
                    503,
                    "EMAIL_DELIVERY_UNAVAILABLE",
                    "Email could not be sent. Please try again shortly.");
        }
    }
}
