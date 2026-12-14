package com.example.gep.domain.user;

import com.example.gep.domain.shared.Email;
import java.util.Objects;

/**
 * Credentials and access level of a person who can log in.
 *
 * <p>Kept apart from {@code Employee} on purpose: the employee is the business identity
 * (department, job role, cost), the account is the security identity (password, role).
 *
 * <p>Domain objects carry the persistence {@code version} so that optimistic locking works across
 * the "load, modify in the domain, save" cycle without the domain knowing about JPA.
 */
public class UserAccount {

    private final Long id;
    private final Email email;
    private String passwordHash;
    private SecurityRole role;
    private String displayName;
    private boolean active;
    private final Long version;

    /** Rebuilds an existing account (used by persistence adapters). */
    public UserAccount(Long id, Email email, String passwordHash, SecurityRole role, String displayName,
            boolean active, Long version) {
        this.id = id;
        this.email = Objects.requireNonNull(email, "email");
        this.passwordHash = requireText(passwordHash, "passwordHash");
        this.role = Objects.requireNonNull(role, "role");
        this.displayName = requireText(displayName, "displayName");
        this.active = active;
        this.version = version;
    }

    /** Creates a new, active account. The password must already be hashed. */
    public static UserAccount create(Email email, String passwordHash, SecurityRole role, String displayName) {
        return new UserAccount(null, email, passwordHash, role, displayName, true, null);
    }

    public boolean canLogIn() {
        return active;
    }

    public void changePasswordHash(String newPasswordHash) {
        this.passwordHash = requireText(newPasswordHash, "passwordHash");
    }

    public void changeRole(SecurityRole newRole) {
        this.role = Objects.requireNonNull(newRole, "role");
    }

    public void rename(String newDisplayName) {
        this.displayName = requireText(newDisplayName, "displayName");
    }

    public void deactivate() {
        this.active = false;
    }

    public void activate() {
        this.active = true;
    }

    public Long getId() {
        return id;
    }

    public Email getEmail() {
        return email;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public SecurityRole getRole() {
        return role;
    }

    public String getDisplayName() {
        return displayName;
    }

    public boolean isActive() {
        return active;
    }

    public Long getVersion() {
        return version;
    }

    private static String requireText(String value, String name) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(name + " is required");
        }
        return value.trim();
    }
}
