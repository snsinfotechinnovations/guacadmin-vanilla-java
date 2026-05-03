package com.guacadmin.service;

import com.guacadmin.dto.LoginResult;
import com.guacadmin.model.AppUser;

public interface AuthService {
    LoginResult login(String username, String password, String ipAddress, String userAgent);
    void logout(String username, String ipAddress);
    AppUser.Role getRoleForSession(jakarta.servlet.http.HttpSession session);
}
