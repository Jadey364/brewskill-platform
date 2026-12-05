package edu.hcmute.brewskill.identity.service;

import org.springframework.security.oauth2.core.oidc.user.OidcUser;

public interface GoogleIdentityService {
    String handoff(OidcUser identity);

    String handoff(OidcUser identity, boolean remember);

    String reauthenticate(OidcUser identity);
}
