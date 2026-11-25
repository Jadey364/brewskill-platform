package edu.hcmute.brewskill.identity.dao;

import edu.hcmute.brewskill.identity.entity.User;
import java.util.Optional;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface UserRepository extends JpaRepository<User, Long> {
    @Query("select (count(u) > 0) from User u where u.username = :username or u.email = :email")
    boolean existsByUsernameOrEmail(String username, String email);

    @Query("select u.id from User u where u.email = :email")
    Optional<Long> findIdByEmail(String email);

    @Query(value = "select id from users where id = :id for update", nativeQuery = true)
    Optional<Long> lockIdentity(Long id);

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
