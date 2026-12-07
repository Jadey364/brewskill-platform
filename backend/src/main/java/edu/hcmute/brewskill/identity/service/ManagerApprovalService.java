package edu.hcmute.brewskill.identity.service;

import edu.hcmute.brewskill.identity.dto.ManagerRequestView;
import java.util.List;

public interface ManagerApprovalService {
    List<ManagerRequestView> pending(int page);

    List<ManagerRequestView> pending(int page, String search);

    List<ManagerRequestView> history(int page, String status);

    List<ManagerRequestView> history(int page, String status, String search);

    ManagerRequestView review(Long id, boolean approved, String reason);
}
