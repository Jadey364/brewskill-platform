package edu.hcmute.brewskill.identity.service;

import edu.hcmute.brewskill.identity.domain.Role;
import edu.hcmute.brewskill.identity.dto.TrainingIdentityPage;
import edu.hcmute.brewskill.identity.dto.TrainingIdentityRef;
import java.util.Collection;
import java.util.List;
import java.util.Map;

public interface TrainingIdentityCatalog {
    /** Trusted scoped readers may display retained accounts regardless of current eligibility. */
    Map<Long, TrainingIdentityRef> readReferences(Collection<Long> ids);

    TrainingIdentityPage eligiblePage(Role role, String search, int page, int size);

    List<TrainingIdentityRef> eligibleUsers(Role role, String search, int page, int size);

    /** Locks actor and the complete discovered ID union until the caller transaction ends. */
    Map<Long, TrainingIdentityRef> lockReferences(Collection<Long> ids);
}
