package edu.hcmute.brewskill.identity.service;

import org.springframework.security.oauth2.core.oidc.user.OidcUser;

public interface GoogleIdentityService {
    String handoff(OidcUser identity);
}
