package com.guacadmin.service;

import com.guacadmin.config.PasswordHasher;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PasswordHasherTest {

    private final PasswordHasher hasher = new PasswordHasher();

    @Test
    void hash_producesNonNullResult() {
        String hash = hasher.hash("password123");
        assertNotNull(hash);
        assertNotEquals("password123", hash);
    }

    @Test
    void hash_producesUniqueSalts() {
        String h1 = hasher.hash("samepassword");
        String h2 = hasher.hash("samepassword");
        assertNotEquals(h1, h2, "BCrypt should produce different hashes for same input due to random salt");
    }

    @Test
    void verify_returnsTrueForCorrectPassword() {
        String hash = hasher.hash("correcthorse");
        assertTrue(hasher.verify("correcthorse", hash));
    }

    @Test
    void verify_returnsFalseForWrongPassword() {
        String hash = hasher.hash("correcthorse");
        assertFalse(hasher.verify("wrongpassword", hash));
    }

    @Test
    void verify_handlesNullGracefully() {
        assertFalse(hasher.verify(null, "$2a$12$somevalidhash"));
        assertFalse(hasher.verify("password", null));
    }

    @Test
    void hash_throwsOnBlankInput() {
        assertThrows(IllegalArgumentException.class, () -> hasher.hash(""));
        assertThrows(IllegalArgumentException.class, () -> hasher.hash(null));
    }
}
