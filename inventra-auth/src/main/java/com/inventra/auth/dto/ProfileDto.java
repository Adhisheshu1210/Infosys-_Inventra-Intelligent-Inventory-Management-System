package com.inventra.auth.dto;

public class ProfileDto {
    private String username;
    private String email;
    private String role;
    private boolean verified;

    public ProfileDto() {
    }

    public ProfileDto(String username, String email, String role, boolean verified) {
        this.username = username;
        this.email = email;
        this.role = role;
        this.verified = verified;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public boolean isVerified() {
        return verified;
    }

    public void setVerified(boolean verified) {
        this.verified = verified;
    }
}
