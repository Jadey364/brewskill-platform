package edu.hcmute.brewskill.training.service.impl;

import static edu.hcmute.brewskill.training.domain.TrainingValidation.queryPattern;

import edu.hcmute.brewskill.identity.domain.Role;
import edu.hcmute.brewskill.identity.service.*;
import edu.hcmute.brewskill.training.dao.AssignmentNoticeRepository;
import edu.hcmute.brewskill.training.dto.*;
import edu.hcmute.brewskill.training.service.*;
import java.util.List;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.*;

@Service
public class AssignmentNoticeServiceImpl implements AssignmentNoticeService {
    private final AssignmentNoticeRepository notices;
    private final CurrentIdentityFacade identities;
    private final TrainingIdentityCatalog accounts;

    public AssignmentNoticeServiceImpl(
            AssignmentNoticeRepository notices,
            CurrentIdentityFacade identities,
            TrainingIdentityCatalog accounts) {
        this.notices = notices;
        this.identities = identities;
        this.accounts = accounts;
    }

    @Override
    @Transactional(readOnly = true, isolation = Isolation.REPEATABLE_READ)
    public TrainingPage<AssignmentNoticeView> listMine(int page, int size) {
        var actor = identities.requireCurrentIdentity();
        if (!actor.activeRoles().equals(java.util.Set.of(Role.BARISTA)))
            throw new TrainingFailure(403, "FORBIDDEN", "Access is denied.");
        accounts.readReferences(List.of());
        queryPattern("", page, size);
        var rows = notices.recipientPage(actor.userId(), PageRequest.of(page, size));
        return new TrainingPage<>(
                rows.getContent(), page, size, rows.getTotalElements(), rows.getTotalPages());
    }
}
