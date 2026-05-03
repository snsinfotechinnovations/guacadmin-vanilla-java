package com.guacadmin.service;

import com.guacadmin.model.AppUser;
import java.util.List;
import java.util.Optional;

public interface UserService {
    AppUser createUser(AppUser user, String createdByUsername, String ipAddress);
    void updateUser(AppUser user, String updatedByUsername, String ipAddress);
    void deleteUser(Long id, String deletedByUsername, String ipAddress);
    void lockUser(Long id, String adminUsername, String ipAddress);
    void unlockUser(Long id, String adminUsername, String ipAddress);
    void changePassword(Long id, String newPassword, String adminUsername, String ipAddress);
    void initiatePasswordReset(String email, String ipAddress);
    void completePasswordReset(String token, String newPassword);
    Optional<AppUser> findById(Long id);
    Optional<AppUser> findByUsername(String username);
    List<AppUser> findAll(int page, int pageSize);
    int countAll();
}
