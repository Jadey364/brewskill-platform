package edu.hcmute.brewskill.identity.service;

import edu.hcmute.brewskill.identity.dto.AccountSecurityRequests.*;
import edu.hcmute.brewskill.identity.dto.LoginResult;

public interface AccountSecurityService {
    Challenge link(Link input, String googleProof, String peer);

    LoginResult verifyEmail(Verification input, String peer);

    LoginResult removeEmail(Reauthenticate input, String googleProof, String peer);

    Challenge recover(Recovery input, String peer);

    ResetAuthorization verifyRecovery(Verification input, String peer);

    void reset(Reset input, String peer);
}
