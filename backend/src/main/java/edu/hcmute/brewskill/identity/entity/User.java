package edu.hcmute.brewskill.identity.entity;

import edu.hcmute.brewskill.identity.domain.AccountStatus;
import edu.hcmute.brewskill.identity.domain.OnboardingStatus;
import edu.hcmute.brewskill.identity.domain.Role;
import edu.hcmute.brewskill.identity.domain.RolePolicy;
import jakarta.persistence.*;
import java.time.Instant;
import java.util.HashSet;
import java.util.Locale;
import java.util.Objects;
import java.util.Set;

@Entity
@Table(name = "users")
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(length = 100, unique = true)
    private String username;

    @Column(length = 254, unique = true)
    private String email;

    @Column(name = "email_verified_at")
    private Instant emailVerifiedAt;

    @Column(name = "legacy_email_login", nullable = false)
    private boolean legacyEmailLogin;

    @Column(name = "password_hash", length = 100)
    private String passwordHash;

    @Column(name = "full_name", nullable = false, length = 200)
    private String fullName;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 16)
    private AccountStatus status;

    @Enumerated(EnumType.STRING)
    @Column(name = "onboarding_status", nullable = false, length = 24)
    private OnboardingStatus onboardingStatus = OnboardingStatus.NOT_SELECTED;

    @Column(name = "google_subject", unique = true, length = 255)
    private String googleSubject;

    @org.hibernate.annotations.CreationTimestamp(source = org.hibernate.annotations.SourceType.DB)
    @Column(name = "created_at", updatable = false)
    private Instant createdAt;

    @Column(name = "google_picture_url", length = 1024)
    private String googlePictureUrl;

    @Column(name = "avatar_key", length = 40)
    private String avatarKey;

    @Column(name = "last_login_at", insertable = false, updatable = false)
    private Instant lastLoginAt;

    public Instant getLastLoginAt() {
        return lastLoginAt;
    }

    @Version
    @Column(name = "authorization_version", nullable = false)
    private long authorizationVersion;

    @ElementCollection
    @CollectionTable(name = "user_roles", joinColumns = @JoinColumn(name = "user_id"))
    @Enumerated(EnumType.STRING)
    @Column(name = "role", nullable = false, length = 16)
    private Set<Role> roles = new HashSet<>();

    @ElementCollection
    @CollectionTable(name = "user_default_roles", joinColumns = @JoinColumn(name = "user_id"))
    @Enumerated(EnumType.STRING)
    @Column(name = "role", nullable = false, length = 16)
    private Set<Role> defaultActiveRoles = new HashSet<>();

    protected User() {}

    public static User passwordUser(
            String username, String email, String fullName, String passwordHash, Set<Role> roles) {
        User user = new User();
        if (username == null || !username.matches("[A-Za-z0-9._-]{3,100}")) {
            throw new IllegalArgumentException("A valid username is required.");
        }
        user.username = username.toLowerCase(Locale.ROOT);
        user.email =
                email == null || email.isBlank() ? null : email.strip().toLowerCase(Locale.ROOT);
        // Controlled provisioning preserves historical login compatibility, not recovery trust.
        user.legacyEmailLogin = true;
        user.fullName = Objects.requireNonNull(fullName).strip();
        user.passwordHash = Objects.requireNonNull(passwordHash);
        user.status = AccountStatus.ACTIVE;
        user.roles.addAll(RolePolicy.requireCompatible(roles));
        user.defaultActiveRoles.addAll(roles);
        user.onboardingStatus = OnboardingStatus.COMPLETED;
        return user;
    }

    public static User publicRegistration(
            String username, String email, String fullName, String passwordHash) {
        User user = new User();
        user.username = username;
        user.email = email;
        user.fullName = fullName;
        user.passwordHash = passwordHash;
        user.status = AccountStatus.ACTIVE;
        return user;
    }

    public static User googleRegistration(String subject, String email, String fullName) {
        return googleRegistration(
                subject,
                email,
                fullName,
                "google." + java.util.UUID.randomUUID().toString().replace("-", ""));
    }

    public static User googleRegistration(
            String subject, String email, String fullName, String username) {
        if (username == null || !username.matches("[a-z0-9._-]{3,100}"))
            throw new IllegalArgumentException("A valid username is required.");
        User user = publicRegistration(username, email, fullName, null);
        user.googleSubject = Objects.requireNonNull(subject);
        return user;
    }

    public void selectRoles(Set<Role> selected) {
        requireOnboarding(OnboardingStatus.NOT_SELECTED);
        Set<Role> validated = RolePolicy.requireCompatible(selected);
        if (validated.contains(Role.ADMIN) || validated.contains(Role.MANAGER))
            throw new IllegalArgumentException("These roles require controlled provisioning.");
        completeOnboarding(validated);
    }

    public void requestManager() {
        requireOnboarding(OnboardingStatus.NOT_SELECTED);
        onboardingStatus = OnboardingStatus.PENDING_APPROVAL;
    }

    public void reviewManager(boolean approved) {
        requireOnboarding(OnboardingStatus.PENDING_APPROVAL);
        if (approved) completeOnboarding(Set.of(Role.MANAGER));
        else onboardingStatus = OnboardingStatus.NOT_SELECTED;
    }

    private void requireOnboarding(OnboardingStatus expected) {
        if (status != AccountStatus.ACTIVE || onboardingStatus != expected || !roles.isEmpty())
            throw new IllegalStateException("The account is not eligible for this transition.");
    }

    private void completeOnboarding(Set<Role> selected) {
        roles.addAll(selected);
        defaultActiveRoles.addAll(selected);
        onboardingStatus = OnboardingStatus.COMPLETED;
    }

    public void replaceRoles(Set<Role> newRoles) {
        Set<Role> validated = RolePolicy.requireCompatible(newRoles);
        if (!roles.equals(validated)) {
            roles.clear();
            roles.addAll(validated);
            defaultActiveRoles.clear();
            defaultActiveRoles.addAll(validated);
        }
    }

    public void changeStatus(AccountStatus newStatus) {
        status = Objects.requireNonNull(newStatus);
    }

    public Long getId() {
        return id;
    }

    public String getUsername() {
        return username;
    }

    public String getEmail() {
        return email;
    }

    public Instant getEmailVerifiedAt() {
        return emailVerifiedAt;
    }

    public boolean canSignInWithEmail() {
        return legacyEmailLogin || emailVerifiedAt != null;
    }

    public void verifyEmail(String address, Instant now) {
        email = Objects.requireNonNull(address);
        emailVerifiedAt = Objects.requireNonNull(now);
        legacyEmailLogin = false;
    }

    public void removeEmail() {
        email = null;
        emailVerifiedAt = null;
        legacyEmailLogin = false;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public String getFullName() {
        return fullName;
    }

    public AccountStatus getStatus() {
        return status;
    }

    public long getAuthorizationVersion() {
        return authorizationVersion;
    }

    public Set<Role> getRoles() {
        return Set.copyOf(roles);
    }

    public Set<Role> getDefaultActiveRoles() {
        return Set.copyOf(defaultActiveRoles);
    }

    public OnboardingStatus getOnboardingStatus() {
        return onboardingStatus;
    }

    public void updateProfile(String name, String email) {
        this.fullName = Objects.requireNonNull(name);
        this.email = email;
    }

    public void changePassword(String hash) {
        passwordHash = Objects.requireNonNull(hash);
    }

    public void setAvatarKey(String key) {
        avatarKey = key;
    }

    public void updateGooglePicture(String url) {
        googlePictureUrl = url;
    }

    public boolean hasLocalPassword() {
        return passwordHash != null;
    }

    public boolean hasGoogleIdentity() {
        return googleSubject != null;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public String getGooglePictureUrl() {
        return googlePictureUrl;
    }

    public String getAvatarKey() {
        return avatarKey;
    }
}
