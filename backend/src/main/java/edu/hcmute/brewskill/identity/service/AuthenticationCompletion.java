package edu.hcmute.brewskill.identity.service;

import edu.hcmute.brewskill.identity.dto.LoginResult;

public interface AuthenticationCompletion {
    LoginResult complete(Long userId, long expectedVersion);

    LoginResult complete(Long userId, long expectedVersion, boolean rememberMe);

    LoginResult exchangeGoogle(String handoff);
}
