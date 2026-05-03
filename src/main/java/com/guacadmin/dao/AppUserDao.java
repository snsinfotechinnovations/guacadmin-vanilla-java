package com.guacadmin.dao;

import com.guacadmin.model.AppUser;
import java.util.List;
import java.util.Optional;

public interface AppUserDao {
    Optional<AppUser> findById(Long id);
    Optional<AppUser> findByUsername(String username);
    Optional<AppUser> findByEmail(String email);
    Optional<AppUser> findByPasswordResetToken(String token);
    List<AppUser> findAll(int page, int pageSize);
    int countAll();
    AppUser save(AppUser user);
    void update(AppUser user);
    void delete(Long id);
    boolean existsByUsername(String username);
    boolean existsByEmail(String email);
    void incrementFailedAttempts(Long id);
    void resetFailedAttempts(Long id);
    void updateLastLogin(Long id);
    void lockAccount(Long id, java.time.LocalDateTime lockedUntil);
    void unlockAccount(Long id);
}
