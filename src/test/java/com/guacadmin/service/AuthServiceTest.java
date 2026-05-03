package com.guacadmin.service;

import com.guacadmin.config.AppConfig;
import com.guacadmin.config.PasswordHasher;
import com.guacadmin.dao.AppUserDao;
import com.guacadmin.dto.LoginResult;
import com.guacadmin.model.AppUser;
import com.guacadmin.service.impl.AuthServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import org.mockito.quality.Strictness;
import org.mockito.junit.jupiter.MockitoSettings;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT) // Add this line
class AuthServiceTest {

    @Mock AppUserDao userDao;
    @Mock AuditService auditService;
    @Mock EmailService emailService;
    @Mock AppConfig config;

    PasswordHasher passwordHasher = new PasswordHasher();
    AuthServiceImpl authService;

    private AppUser testUser;
    private static final String RAW_PASSWORD = "SecurePass@1";

    @BeforeEach
    void setUp() {
        authService = new AuthServiceImpl(userDao, auditService, emailService, passwordHasher, config);

        testUser = new AppUser();
        testUser.setId(1L);
        testUser.setUsername("testuser");
        testUser.setEmail("test@example.com");
        testUser.setPasswordHash(passwordHasher.hash(RAW_PASSWORD));
        testUser.setRole(AppUser.Role.USER);
        testUser.setEnabled(true);
        testUser.setAccountLocked(false);
        testUser.setFailedLoginAttempts(0);

        lenient().when(config.getMaxFailedAttempts()).thenReturn(5);
        when(config.getLockDurationMinutes()).thenReturn(30);
    }

    @Test
    void login_withValidCredentials_returnsSuccess() {
        when(userDao.findByUsername("testuser")).thenReturn(Optional.of(testUser));

        LoginResult result = authService.login("testuser", RAW_PASSWORD, "127.0.0.1", "TestAgent");

        assertTrue(result.isSuccess());
        assertEquals("testuser", result.getUsername());
        assertEquals("USER", result.getRole());
        verify(userDao).resetFailedAttempts(1L);
        verify(userDao).updateLastLogin(1L);
    }

    @Test
    void login_withWrongPassword_returnsFailure() {
        when(userDao.findByUsername("testuser")).thenReturn(Optional.of(testUser));

        LoginResult result = authService.login("testuser", "wrongpassword", "127.0.0.1", "TestAgent");

        assertFalse(result.isSuccess());
        assertEquals(LoginResult.Status.INVALID_CREDENTIALS, result.getStatus());
        verify(userDao).incrementFailedAttempts(1L);
    }

    @Test
    void login_withUnknownUser_returnsFailure() {
        when(userDao.findByUsername("nobody")).thenReturn(Optional.empty());

        LoginResult result = authService.login("nobody", "pass", "127.0.0.1", "TestAgent");

        assertFalse(result.isSuccess());
        assertEquals(LoginResult.Status.INVALID_CREDENTIALS, result.getStatus());
    }

    @Test
    void login_withLockedAccount_returnsLocked() {
        testUser.setAccountLocked(true);
        testUser.setLockedUntil(LocalDateTime.now().plusHours(1));
        when(userDao.findByUsername("testuser")).thenReturn(Optional.of(testUser));

        LoginResult result = authService.login("testuser", RAW_PASSWORD, "127.0.0.1", "TestAgent");

        assertFalse(result.isSuccess());
        assertEquals(LoginResult.Status.ACCOUNT_LOCKED, result.getStatus());
    }

    @Test
    void login_withExpiredLock_autoUnlocksAndSucceeds() {
        testUser.setAccountLocked(true);
        testUser.setLockedUntil(LocalDateTime.now().minusMinutes(1)); // expired
        when(userDao.findByUsername("testuser")).thenReturn(Optional.of(testUser));

        LoginResult result = authService.login("testuser", RAW_PASSWORD, "127.0.0.1", "TestAgent");

        assertTrue(result.isSuccess());
        verify(userDao).unlockAccount(1L);
    }

    @Test
    void login_withDisabledAccount_returnsDisabled() {
        testUser.setEnabled(false);
        when(userDao.findByUsername("testuser")).thenReturn(Optional.of(testUser));

        LoginResult result = authService.login("testuser", RAW_PASSWORD, "127.0.0.1", "TestAgent");

        assertFalse(result.isSuccess());
        assertEquals(LoginResult.Status.ACCOUNT_DISABLED, result.getStatus());
    }

    @Test
    void login_afterMaxFailedAttempts_locksAccount() {
        testUser.setFailedLoginAttempts(4); // one more will trigger lock
        when(userDao.findByUsername("testuser")).thenReturn(Optional.of(testUser));

        authService.login("testuser", "wrongpassword", "127.0.0.1", "TestAgent");

        verify(userDao).lockAccount(eq(1L), any(LocalDateTime.class));
        verify(emailService).sendAccountLockedEmail(eq("test@example.com"), eq("testuser"));
    }
}
