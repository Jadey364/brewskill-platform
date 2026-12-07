package edu.hcmute.brewskill.identity.dao;

import edu.hcmute.brewskill.identity.entity.ManagerRoleRequest;
import java.util.*;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.*;

public interface ManagerRequestRepository extends JpaRepository<ManagerRoleRequest, Long> {
    Optional<ManagerRoleRequest> findFirstByUserIdOrderByIdDesc(Long userId);

    List<ManagerRoleRequest> findByStatusOrderByCreatedAtAscIdAsc(String status, Pageable page);

    @Query(
            "select r from ManagerRoleRequest r where r.status <> 'PENDING' and (:status = 'PROCESSED' or r.status = :status) order by r.reviewedAt desc, r.id desc")
    List<ManagerRoleRequest> findHistory(String status, Pageable page);

    @Query(
            "select r from ManagerRoleRequest r, User u where u.id=r.userId and r.status='PENDING' and (lower(u.fullName) like :pattern escape '!' or lower(u.username) like :pattern escape '!') order by r.createdAt asc, r.id asc")
    List<ManagerRoleRequest> searchPending(String pattern, Pageable page);

    @Query(
            "select r from ManagerRoleRequest r, User u where u.id=r.userId and r.status <> 'PENDING' and (:status='PROCESSED' or r.status=:status) and (lower(u.fullName) like :pattern escape '!' or lower(u.username) like :pattern escape '!') order by r.reviewedAt desc, r.id desc")
    List<ManagerRoleRequest> searchHistory(String status, String pattern, Pageable page);

    @Query("select r.userId from ManagerRoleRequest r where r.id=:id")
    Optional<Long> findUserId(Long id);
}
