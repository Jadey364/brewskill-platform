package edu.hcmute.brewskill.identity.service;

import edu.hcmute.brewskill.identity.dto.RegistrationRequest;

public interface RegistrationService {
    void register(RegistrationRequest request, String peer);
}
