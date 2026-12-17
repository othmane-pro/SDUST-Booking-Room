package edu.sdust.srb.model;

import java.io.Serializable;

/**
 * JavaBean for a registered user (student or administrator).
 * Private fields + public no-arg constructor + getters/setters, so JSP EL
 * can read it with ${sessionScope.user.fullName}.
 */
public class User implements Serializable {
    private static final long serialVersionUID = 1L;

    public static final String ROLE_STUDENT = "student";
    public static final String ROLE_ADMIN = "admin";

    private String username;      // student / staff ID
    private String passwordHash;  // SHA-256, never the plain password
    private String fullName;
    private String email;
    private String role = ROLE_STUDENT;

    public User() { }

    public User(String username, String passwordHash, String fullName, String email, String role) {
        this.username = username;
        this.passwordHash = passwordHash;
        this.fullName = fullName;
        this.email = email;
        this.role = role;
    }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getPasswordHash() { return passwordHash; }
    public void setPasswordHash(String passwordHash) { this.passwordHash = passwordHash; }

    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }

    /** Read in EL as ${user.admin}. */
    public boolean isAdmin() { return ROLE_ADMIN.equals(role); }

    /** First letter for the avatar circle in the navbar. */
    public String getInitial() {
        return (fullName == null || fullName.isEmpty()) ? "?" : fullName.substring(0, 1).toUpperCase();
    }
}
