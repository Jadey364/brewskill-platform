package edu.hcmute.brewskill.identity.security;

import com.nimbusds.jose.jwk.JWKSet;
import com.nimbusds.jose.jwk.RSAKey;
import com.nimbusds.jose.jwk.source.ImmutableJWKSet;
import edu.hcmute.brewskill.identity.config.AuthenticationProperties;
import edu.hcmute.brewskill.identity.config.GoogleProperties;
import edu.hcmute.brewskill.identity.config.RegistrationProperties;
import java.io.InputStream;
import java.security.interfaces.RSAPrivateKey;
import java.security.interfaces.RSAPublicKey;
import java.time.Clock;
import java.time.Duration;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.ResourceLoader;
import org.springframework.security.converter.RsaKeyConverters;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.core.DelegatingOAuth2TokenValidator;
import org.springframework.security.oauth2.jose.jws.SignatureAlgorithm;
import org.springframework.security.oauth2.jwt.*;

@Configuration
@EnableConfigurationProperties({
    AuthenticationProperties.class,
    RegistrationProperties.class,
    GoogleProperties.class,
    edu.hcmute.brewskill.identity.config.AccountSecurityProperties.class,
    edu.hcmute.brewskill.identity.config.AvatarProperties.class
})
public class JwtConfiguration {
    @Bean
    Clock identityClock() {
        return Clock.systemUTC();
    }

    @Bean
    PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder(12);
    }

    @Bean
    RSAKey signingKey(AuthenticationProperties properties, ResourceLoader resources) {
        if (properties.issuer() == null
                || properties.issuer().isBlank()
                || properties.audience() == null
                || properties.audience().isBlank()
                || properties.accessTtl() == null
                || properties.accessTtl().compareTo(Duration.ofMinutes(1)) < 0
                || properties.accessTtl().compareTo(Duration.ofMinutes(15)) > 0
                || properties.privateKey() == null
                || !properties.privateKey().startsWith("file:")
                || properties.publicKey() == null
                || !properties.publicKey().startsWith("file:")) {
            throw new IllegalStateException(
                    "Valid issuer, audience, access TTL (1-15 minutes) and external key files are required.");
        }
        try (InputStream privateStream =
                        resources.getResource(properties.privateKey()).getInputStream();
                InputStream publicStream =
                        resources.getResource(properties.publicKey()).getInputStream()) {
            RSAPrivateKey privateKey = RsaKeyConverters.pkcs8().convert(privateStream);
            RSAPublicKey publicKey = RsaKeyConverters.x509().convert(publicStream);
            if (privateKey == null
                    || publicKey == null
                    || publicKey.getModulus().bitLength() < 2048
                    || !publicKey.getModulus().equals(privateKey.getModulus())) {
                throw new IllegalStateException("Invalid signing key pair.");
            }
            return new RSAKey.Builder(publicKey)
                    .privateKey(privateKey)
                    .keyID("brewskill-access")
                    .build();
        } catch (Exception exception) {
            throw new IllegalStateException(
                    "A valid matching RSA signing key pair of at least 2048 bits is required.");
        }
    }

    @Bean
    JwtEncoder jwtEncoder(RSAKey signingKey) {
        return new NimbusJwtEncoder(new ImmutableJWKSet<>(new JWKSet(signingKey)));
    }

    @Bean
    JwtDecoder jwtDecoder(RSAKey signingKey, AuthenticationProperties properties, Clock clock)
            throws Exception {
        NimbusJwtDecoder decoder =
                NimbusJwtDecoder.withPublicKey(signingKey.toRSAPublicKey())
                        .signatureAlgorithm(SignatureAlgorithm.RS256)
                        .build();
        JwtTimestampValidator timestamps = new JwtTimestampValidator(Duration.ZERO);
        timestamps.setClock(clock);
        decoder.setJwtValidator(
                new DelegatingOAuth2TokenValidator<>(
                        timestamps,
                        new JwtIssuerValidator(properties.issuer()),
                        new AccessClaimsValidator(properties, clock)));
        return decoder;
    }
}
