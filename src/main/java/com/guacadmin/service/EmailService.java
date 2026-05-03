package com.guacadmin.service;

public interface EmailService {
    void sendPasswordResetEmail(String toEmail, String token, String baseUrl);
    void sendAccountLockedEmail(String toEmail, String username);
    void sendAlertEmail(String toEmail, String subject, String body);
}
