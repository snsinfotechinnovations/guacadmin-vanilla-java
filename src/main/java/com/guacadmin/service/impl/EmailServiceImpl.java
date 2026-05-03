package com.guacadmin.service.impl;

import com.guacadmin.config.AppConfig;
import com.guacadmin.service.EmailService;
import jakarta.mail.*;
import jakarta.mail.internet.InternetAddress;
import jakarta.mail.internet.MimeMessage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Properties;

public class EmailServiceImpl implements EmailService {

    private static final Logger log = LoggerFactory.getLogger(EmailServiceImpl.class);
    private final AppConfig config;
    private Session mailSession;

    public EmailServiceImpl(AppConfig config) {
        this.config = config;
        initSession();
    }

    private void initSession() {
        Properties props = new Properties();
        props.put("mail.smtp.host", config.getSmtpHost());
        props.put("mail.smtp.port", String.valueOf(config.getSmtpPort()));
        props.put("mail.smtp.auth", "true");
        props.put("mail.smtp.starttls.enable", "true");

        mailSession = Session.getInstance(props, new Authenticator() {
            @Override
            protected PasswordAuthentication getPasswordAuthentication() {
                return new PasswordAuthentication(config.getMailUsername(), config.getMailPassword());
            }
        });
    }

    @Override
    public void sendPasswordResetEmail(String toEmail, String token, String baseUrl) {
        String resetLink = baseUrl + "/reset-password?token=" + token;
        String body = "You have requested a password reset for your Guacamole Admin account.\n\n"
            + "Click the link below to reset your password (valid for 1 hour):\n"
            + resetLink + "\n\n"
            + "If you did not request this, please ignore this email.\n\n"
            + "Guacamole Admin Platform";
        sendEmail(toEmail, "Password Reset - Guacamole Admin", body);
    }

    @Override
    public void sendAccountLockedEmail(String toEmail, String username) {
        String body = "Your Guacamole Admin account '" + username + "' has been locked due to multiple failed login attempts.\n\n"
            + "It will be automatically unlocked after " + "30" + " minutes.\n"
            + "If this was not you, contact your system administrator immediately.\n\n"
            + "Guacamole Admin Platform";
        sendEmail(toEmail, "Account Locked - Guacamole Admin", body);
    }

    @Override
    public void sendAlertEmail(String toEmail, String subject, String body) {
        sendEmail(toEmail, "[ALERT] " + subject + " - Guacamole Admin", body);
    }

    private void sendEmail(String toEmail, String subject, String body) {
        Thread.ofVirtual().start(() -> {
            try {
                Message message = new MimeMessage(mailSession);
                message.setFrom(new InternetAddress(config.getMailFrom()));
                message.setRecipients(Message.RecipientType.TO, InternetAddress.parse(toEmail));
                message.setSubject(subject);
                message.setText(body);
                Transport.send(message);
                log.info("Email sent to {} - Subject: {}", toEmail, subject);
            } catch (MessagingException e) {
                log.error("Failed to send email to {}: {}", toEmail, e.getMessage());
            }
        });
    }
}
