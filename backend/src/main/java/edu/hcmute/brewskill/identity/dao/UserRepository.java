package edu.hcmute.brewskill.identity.dao;

import edu.hcmute.brewskill.identity.domain.AccountStatus;
import edu.hcmute.brewskill.identity.domain.Role;
import edu.hcmute.brewskill.identity.dto.AccountStatistics;
import edu.hcmute.brewskill.identity.entity.User;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface UserRepository extends JpaRepository<User, Long> {
    @Query(
            """
            select u.id from User u where u.status = edu.hcmute.brewskill.identity.domain.AccountStatus.ACTIVE
            and u.onboardingStatus = edu.hcmute.brewskill.identity.domain.OnboardingStatus.COMPLETED
            and :role member of u.roles and :role member of u.defaultActiveRoles
            and (lower(u.fullName) like :pattern escape '!' or lower(u.username) like :pattern escape '!' or lower(u.email) like :pattern escape '!')
            order by u.id
            """)
    Page<Long> findTrainingCandidateIds(Role role, String pattern, Pageable pageable);

    /** Scalar SQL deliberately bypasses managed-entity caches after row locking. */
    @Query(
            value =
                    """
            select u.id,u.full_name,u.email,u.status,u.onboarding_status,r.role,d.role,u.authorization_version,u.username
            from users u left join user_roles r on r.user_id=u.id
            left join user_default_roles d on d.user_id=u.id where u.id in :ids order by u.id
            """,
            nativeQuery = true)
    List<Object[]> trainingReferences(java.util.Collection<Long> ids);

    @Query(
            """
            select u.id from User u
            where (lower(u.fullName) like :pattern escape '!'
                or lower(u.username) like :pattern escape '!'
                or lower(u.email) like :pattern escape '!')
            and (:role is null or :role member of u.roles)
            and (:status is null or u.status = :status)
            """)
    Page<Long> findDirectoryIds(String pattern, Role role, AccountStatus status, Pageable pageable);

    @EntityGraph(attributePaths = "roles")
    @Query("select distinct u from User u where u.id in :ids")
    List<User> findDirectoryAccounts(List<Long> ids);

    @Query(
            """
            select new edu.hcmute.brewskill.identity.dto.AccountStatistics(
                count(u),
                coalesce(sum(case when u.status = edu.hcmute.brewskill.identity.domain.AccountStatus.ACTIVE then 1L else 0L end), 0L),
                coalesce(sum(case when u.status = edu.hcmute.brewskill.identity.domain.AccountStatus.LOCKED then 1L else 0L end), 0L))
            from User u
            """)
    AccountStatistics accountStatistics();

    @org.springframework.data.jpa.repository.Modifying
    @Query(value = "update users set last_login_at=:now where id=:id", nativeQuery = true)
    void recordLogin(Long id, java.time.Instant now);

    @Query("select r, count(u) from User u left join u.roles r group by r")
    List<Object[]> directoryRoleCounts();

    @Query("select (count(u) > 0) from User u where u.username = :username or u.email = :email")
    boolean existsByUsernameOrEmail(String username, String email);

    @Query("select u.id from User u where u.email = :email")
    Optional<Long> findIdByEmail(String email);

    @Query(value = "select id from users where id = :id for update", nativeQuery = true)
    Optional<Long> lockIdentity(Long id);

    @Query(
            value =
                    "select 1 from pg_advisory_xact_lock(hashtextextended('brewskill.username:' || :username, 0))",
            nativeQuery = true)
    Integer lockUsername(String username);

    /** Do not wait while holding another row: existing approval writers lock the actor first. */
    @Query(value = "select id from users where id = :id for update nowait", nativeQuery = true)
    Optional<Long> lockManagedIdentity(Long id);

    /** Serialize development bootstrap across application instances in one transaction. */
    @Query(value = "select 1 from pg_advisory_xact_lock(72431001)", nativeQuery = true)
    Integer acquireBootstrapLock();

    @EntityGraph(attributePaths = {"roles", "defaultActiveRoles"})
    @Query("select u from User u where u.username = :identifier or u.email = :identifier")
    Optional<User> findByIdentifier(String identifier);

    @Override
    @EntityGraph(attributePaths = {"roles", "defaultActiveRoles"})
    Optional<User> findById(Long id);

    @EntityGraph(attributePaths = {"roles", "defaultActiveRoles"})
    Optional<User> findByUsername(String username);

    @Query("select u.id from User u where u.googleSubject = :subject")
    Optional<Long> findIdByGoogleSubject(String subject);
}
