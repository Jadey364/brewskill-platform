package edu.hcmute.brewskill.identity.service;

import edu.hcmute.brewskill.identity.dto.AccountStatistics;
import edu.hcmute.brewskill.identity.dto.UserAccountView;
import edu.hcmute.brewskill.identity.dto.UserDirectory;

public interface UserManagementService {
    UserDirectory directory(int page, int size, String search, String role, String status);

    AccountStatistics statistics();

    UserAccountView details(Long id);

    UserAccountView changeStatus(Long id, long version, boolean lock);
}
