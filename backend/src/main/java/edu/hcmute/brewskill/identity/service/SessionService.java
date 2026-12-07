package edu.hcmute.brewskill.identity.service;

import edu.hcmute.brewskill.identity.dto.LoginResult;

public interface SessionService {
    LoginResult refresh(String token);

    void logout(String token);
}
