package com.guacadmin.dto;

public class LoginResult {
    public enum Status { SUCCESS, INVALID_CREDENTIALS, ACCOUNT_LOCKED, ACCOUNT_DISABLED }

    private final Status status;
    private final String message;
    private final String username;
    private final String role;

    public LoginResult(Status status, String message, String username, String role) {
        this.status = status;
        this.message = message;
        this.username = username;
        this.role = role;
    }

    public static LoginResult success(String username, String role) {
        return new LoginResult(Status.SUCCESS, "Login successful", username, role);
    }
    public static LoginResult failure(Status status, String message) {
        return new LoginResult(status, message, null, null);
    }

    public boolean isSuccess() { return status == Status.SUCCESS; }
    public Status getStatus() { return status; }
    public String getMessage() { return message; }
    public String getUsername() { return username; }
    public String getRole() { return role; }
}
