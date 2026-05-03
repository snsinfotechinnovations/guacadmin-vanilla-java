package com.guacadmin.service;

import com.guacadmin.config.AppConfig;
import com.guacadmin.config.PasswordHasher;
import com.guacadmin.dao.AppUserDao;
import com.guacadmin.exception.AppException;
import com.guacadmin.model.AppUser;
import com.guacadmin.model.AuditLog;
import com.guacadmin.service.impl.UserServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import org.mockito.quality.Strictness;
import org.mockito.junit.jupiter.MockitoSettings;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT) // Add this line
class UserServiceTest {

    @Mock AppUserDao userDao;
    @Mock AuditService auditService;
    @Mock EmailService emailService;
    @Mock AppConfig config;

    PasswordHasher passwordHasher = new PasswordHasher();
    UserServiceImpl userService;

    @BeforeEach
    void setUp() {
        userService = new UserServiceImpl(userDao, auditService, emailService, passwordHasher, config);
        lenient().when(config.getLockDurationMinutes()).thenReturn(30);
        when(config.getAppBaseUrl()).thenReturn("http://localhost:8080/guacadmin");
    }

    @Test
    void createUser_withValidData_savesUserAndAudits() {
        AppUser user = new AppUser();
        user.setUsername("newuser");
        user.setEmail("new@example.com");
        user.setPasswordHash("RawPassword1!");
        user.setRole(AppUser.Role.USER);

        when(userDao.existsByUsername("newuser")).thenReturn(false);
        when(userDao.existsByEmail("new@example.com")).thenReturn(false);
        when(userDao.save(any())).thenAnswer(inv -> {
            AppUser u = inv.getArgument(0);
            u.setId(42L);
            return u;
        });

        AppUser result = userService.createUser(user, "admin", "127.0.0.1");

        assertNotNull(result.getId());
        // Password should now be hashed, not the raw string
        assertNotEquals("RawPassword1!", result.getPasswordHash());
        verify(auditService).log(any(), eq("admin"), eq(AuditLog.ActionType.USER_CREATE),
            eq("newuser"), eq("127.0.0.1"), isNull(), contains("USER"));
    }

    @Test
    void createUser_withDuplicateUsername_throwsException() {
        AppUser user = new AppUser();
        user.setUsername("existing");
        user.setEmail("new@example.com");
        user.setPasswordHash("pass");
        user.setRole(AppUser.Role.USER);

        when(userDao.existsByUsername("existing")).thenReturn(true);

        assertThrows(AppException.class, () ->
            userService.createUser(user, "admin", "127.0.0.1"));
        verify(userDao, never()).save(any());
    }

    @Test
    void deleteUser_withValidId_deletesAndAudits() {
        AppUser user = new AppUser();
        user.setId(5L);
        user.setUsername("todelete");
        when(userDao.findById(5L)).thenReturn(Optional.of(user));

        userService.deleteUser(5L, "admin", "127.0.0.1");

        verify(userDao).delete(5L);
        verify(auditService).log(any(), eq("admin"), eq(AuditLog.ActionType.USER_DELETE),
            eq("todelete"), eq("127.0.0.1"), any(), any());
    }

    @Test
    void deleteUser_withInvalidId_throwsException() {
        when(userDao.findById(999L)).thenReturn(Optional.empty());

        assertThrows(AppException.class, () ->
            userService.deleteUser(999L, "admin", "127.0.0.1"));
    }

    @Test
    void lockUser_auditsLockAction() {
        AppUser user = new AppUser();
        user.setId(3L);
        user.setUsername("lockeduser");
        when(userDao.findById(3L)).thenReturn(Optional.of(user));

        userService.lockUser(3L, "admin", "10.0.0.1");

        verify(userDao).lockAccount(eq(3L), any());
        verify(auditService).log(any(), eq("admin"), eq(AuditLog.ActionType.USER_LOCK),
            eq("lockeduser"), eq("10.0.0.1"), any(), any());
    }

    @Test
    void changePassword_hashesNewPassword() {
        AppUser user = new AppUser();
        user.setId(2L);
        user.setUsername("pwduser");
        user.setPasswordHash("oldhash");
        when(userDao.findById(2L)).thenReturn(Optional.of(user));

        userService.changePassword(2L, "NewPassword1!", "admin", "127.0.0.1");

        verify(userDao).update(argThat(u ->
            !u.getPasswordHash().equals("NewPassword1!") // must be hashed
            && !u.getPasswordHash().equals("oldhash")
        ));
    }
}
