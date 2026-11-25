package edu.hcmute.brewskill.identity.service;

import edu.hcmute.brewskill.identity.dto.LoginRequest;
import edu.hcmute.brewskill.identity.dto.LoginResult;

public interface AuthenticationService {
    LoginResult login(LoginRequest request);
}
