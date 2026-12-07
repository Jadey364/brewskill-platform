package edu.hcmute.brewskill.identity.service;

import edu.hcmute.brewskill.identity.dto.ManagerRequestView;
import java.util.List;

public interface ManagerApprovalService {
    List<ManagerRequestView> pending(int page);

    List<ManagerRequestView> history(int page, String status);

    ManagerRequestView review(Long id, boolean approved, String reason);
}
