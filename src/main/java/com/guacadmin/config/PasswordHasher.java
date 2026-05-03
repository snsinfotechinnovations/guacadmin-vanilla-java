package com.guacadmin.config;

import at.favre.lib.crypto.bcrypt.BCrypt;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * BCrypt password hashing utility.
 * Cost factor 12 is recommended for production (adjust based on hardware).
 */
public class PasswordHasher {

    private static final Logger log = LoggerFactory.getLogger(PasswordHasher.class);
    private static final int COST = 12;

    public String hash(String plainPassword) {
        if (plainPassword == null || plainPassword.isBlank()) {
            throw new IllegalArgumentException("Password cannot be blank");
        }
        return BCrypt.withDefaults().hashToString(COST, plainPassword.toCharArray());
    }

    public boolean verify(String plainPassword, String hashedPassword) {
        if (plainPassword == null || hashedPassword == null) {
            return false;
        }
        try {
            BCrypt.Result result = BCrypt.verifyer().verify(plainPassword.toCharArray(), hashedPassword);
            return result.verified;
        } catch (Exception e) {
            log.warn("BCrypt verification error: {}", e.getMessage());
            return false;
        }
    }

    public static void main(String[] args) {
    System.out.println(new PasswordHasher().hash("admin"));
}
}
