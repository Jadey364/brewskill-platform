package edu.hcmute.brewskill.identity.service.impl;

import edu.hcmute.brewskill.identity.dto.CurrentIdentity;
import edu.hcmute.brewskill.identity.service.AuthenticationFailure;
import edu.hcmute.brewskill.identity.service.CurrentIdentityFacade;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

@Service
public class CurrentIdentityFacadeImpl implements CurrentIdentityFacade {
    @Override
    public CurrentIdentity requireCurrentIdentity() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null
                || !authentication.isAuthenticated()
                || !(authentication.getPrincipal() instanceof CurrentIdentity identity)) {
            throw new AuthenticationFailure(401, "UNAUTHORIZED", "Authentication is required.");
        }
        return identity;
    }
}
