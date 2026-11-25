package edu.hcmute.brewskill.identity.service;

import edu.hcmute.brewskill.identity.dto.CurrentIdentity;

/** Identity only; consumers must enforce enrollment, assignment and ownership separately. */
public interface CurrentIdentityFacade {
    CurrentIdentity requireCurrentIdentity();
}
