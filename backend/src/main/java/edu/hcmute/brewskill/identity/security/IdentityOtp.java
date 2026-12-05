package edu.hcmute.brewskill.identity.security;

import edu.hcmute.brewskill.identity.config.AccountSecurityProperties;
import edu.hcmute.brewskill.identity.dto.AccountSecurityRequests.Challenge;
import java.nio.charset.StandardCharsets;
import java.security.*;
import java.sql.Timestamp;
import java.time.*;
import java.util.*;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

/** One purpose/recipient/version-bound OTP mechanism. Caller owns the transaction. */
@Component
public class IdentityOtp {
    private final JdbcTemplate jdbc;
    private final Clock clock;
    private final AccountSecurityProperties properties;
    private final SecureRandom random = new SecureRandom();

    public IdentityOtp(JdbcTemplate jdbc, Clock clock, AccountSecurityProperties properties) {
        this.jdbc = jdbc;
        this.clock = clock;
        this.properties = properties;
    }

    public Issued issue(Long user, long version, String purpose, String email) {
        String key =
                OpaqueTokens.hash(
                        purpose + ":" + ("EMAIL_LINK".equals(purpose) ? user.toString() : email));
        jdbc.queryForObject(
                "SELECT 1 FROM pg_advisory_xact_lock(hashtextextended(?,72431003))",
                Integer.class,
                key);
        // Keep cleanup inside this request/owner's lock scope; never lock another owner's rows.
        jdbc.update(
                "DELETE FROM identity_email_challenges WHERE expires_at<? AND (user_id=? OR request_key=?)",
                Timestamp.from(clock.instant().minus(Duration.ofDays(1))),
                user,
                key);
        jdbc.update(
                "DELETE FROM identity_reset_grants WHERE user_id=? AND expires_at<?",
                user,
                Timestamp.from(clock.instant().minus(Duration.ofDays(1))));
        var old =
                jdbc.queryForList(
                        "SELECT id,issued_at,email FROM identity_email_challenges WHERE request_key=? FOR UPDATE",
                        key);
        Instant now = clock.instant();
        if (!old.isEmpty()) {
            Instant next =
                    ((Timestamp) old.get(0).get("issued_at"))
                            .toInstant()
                            .plus(properties.resendCooldown());
            if (next.isAfter(now)) {
                if ("EMAIL_LINK".equals(purpose) && !email.equals(old.get(0).get("email")))
                    throw new edu.hcmute.brewskill.identity.service.RateLimitFailure(
                            Math.max(1, Duration.between(now, next).toSeconds()));
                return new Issued(
                        new Challenge(
                                (UUID) old.get(0).get("id"),
                                Math.max(1, Duration.between(now, next).toSeconds()),
                                notice(purpose)),
                        null,
                        email,
                        purpose,
                        user);
            }
        }
        UUID id = UUID.randomUUID();
        String raw = String.format(Locale.ROOT, "%06d", random.nextInt(1_000_000));
        jdbc.update("DELETE FROM identity_email_challenges WHERE request_key=?", key);
        jdbc.update(
                "INSERT INTO identity_email_challenges(id,request_key,user_id,authorization_version,purpose,email,otp_mac,issued_at,expires_at) VALUES (?,?,?,?,?,?,?,?,?)",
                id,
                key,
                user,
                version,
                purpose,
                email,
                mac(id, user, version, purpose, email, raw),
                Timestamp.from(now),
                Timestamp.from(now.plus(properties.otpTtl())));
        return new Issued(
                new Challenge(id, properties.resendCooldown().toSeconds(), notice(purpose)),
                raw,
                email,
                purpose,
                user);
    }

    public Map<String, Object> find(UUID id) {
        var rows = jdbc.queryForList("SELECT * FROM identity_email_challenges WHERE id=?", id);
        return rows.size() == 1 ? rows.get(0) : null;
    }

    public boolean consume(UUID id, String raw, Long user, long version, String purpose) {
        var rows =
                jdbc.queryForList(
                        "SELECT * FROM identity_email_challenges WHERE id=? FOR UPDATE", id);
        if (rows.size() != 1) return false;
        var row = rows.get(0);
        if (!Objects.equals(row.get("user_id"), user)
                || user == null
                || !purpose.equals(row.get("purpose"))
                || ((Number) row.get("authorization_version")).longValue() != version
                || row.get("consumed_at") != null
                || !((Timestamp) row.get("expires_at")).toInstant().isAfter(clock.instant())
                || ((Number) row.get("attempts")).intValue() >= properties.otpAttempts())
            return false;
        jdbc.update("UPDATE identity_email_challenges SET attempts=attempts+1 WHERE id=?", id);
        String expected = mac(id, user, version, purpose, (String) row.get("email"), raw);
        if (!MessageDigest.isEqual(
                expected.getBytes(StandardCharsets.US_ASCII),
                ((String) row.get("otp_mac")).getBytes(StandardCharsets.US_ASCII))) return false;
        jdbc.update(
                "UPDATE identity_email_challenges SET consumed_at=? WHERE id=?",
                Timestamp.from(clock.instant()),
                id);
        return true;
    }

    public void invalidate(UUID id) {
        jdbc.update(
                "UPDATE identity_email_challenges SET consumed_at=? WHERE id=?",
                Timestamp.from(clock.instant()),
                id);
    }

    private String mac(UUID id, Long user, long version, String purpose, String email, String raw) {
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(
                    new SecretKeySpec(
                            Base64.getDecoder().decode(properties.otpKey()), "HmacSHA256"));
            return HexFormat.of()
                    .formatHex(
                            mac.doFinal(
                                    (id + "|" + user + "|" + version + "|" + purpose + "|" + email
                                                    + "|" + raw)
                                            .getBytes(StandardCharsets.UTF_8)));
        } catch (GeneralSecurityException error) {
            throw new IllegalStateException("OTP protection is unavailable.");
        }
    }

    private String notice(String purpose) {
        return "PASSWORD_RESET".equals(purpose)
                ? "If this account is eligible, a code will arrive shortly. Without a verified recovery email, contact an administrator."
                : "Enter the code sent to your email. Your current email stays unchanged until verification succeeds.";
    }

    public record Issued(
            Challenge response, String raw, String email, String purpose, Long userId) {
        @Override
        public String toString() {
            return "IssuedOtp[redacted]";
        }
    }
}
