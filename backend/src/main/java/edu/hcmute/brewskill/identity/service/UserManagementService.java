package edu.hcmute.brewskill.identity.service;

import edu.hcmute.brewskill.identity.dto.AccountStatistics;
import edu.hcmute.brewskill.identity.dto.UserAccountView;
import edu.hcmute.brewskill.identity.dto.UserDirectory;

public interface UserManagementService {
    default UserDirectory directory(int page, int size, String search, String role, String status) {
        return directory(page, size, search, role, status, "id:asc");
    }

    UserDirectory directory(
            int page, int size, String search, String role, String status, String sort);

    AccountStatistics statistics();

    UserAccountView details(Long id);

    UserAccountView changeStatus(Long id, long version, String action, String reason);

    UserAccountView changeRole(
            Long id, long version, edu.hcmute.brewskill.identity.domain.Role role, String reason);

    edu.hcmute.brewskill.identity.dto.AdministrativeAuditPage audit(
            int page,
            int size,
            String search,
            String action,
            Long actor,
            Long target,
            java.time.Instant from,
            java.time.Instant to);
}
