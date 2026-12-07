package edu.hcmute.brewskill.identity.service.impl;

import edu.hcmute.brewskill.identity.dao.UserRepository;
import edu.hcmute.brewskill.identity.service.AuthenticationFailure;
import java.util.UUID;
import java.util.function.Supplier;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.*;

@Component
public class GoogleUsernameAllocator {
    private final UserRepository users;
    private final Supplier<String> candidates;

    @Autowired
    public GoogleUsernameAllocator(UserRepository users) {
        this(users, () -> "google." + UUID.randomUUID().toString().replace("-", ""));
    }

    GoogleUsernameAllocator(UserRepository users, Supplier<String> candidates) {
        this.users = users;
        this.candidates = candidates;
    }

    @Transactional(propagation = Propagation.MANDATORY)
    public String allocate() {
        for (int attempt = 0; attempt < 10; attempt++) {
            String candidate = candidates.get();
            users.lockUsername(candidate);
            if (users.findByUsername(candidate).isEmpty()) return candidate;
        }
        throw new AuthenticationFailure(
                503, "IDENTITY_UNAVAILABLE", "Sign-in could not be completed. Please try again.");
    }
}
