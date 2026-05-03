package com.guacadmin.dao;

import com.guacadmin.model.GuacamoleUser;
import java.util.List;
import java.util.Optional;

public interface GuacamoleUserDao {
    List<GuacamoleUser> findAll(int page, int pageSize);
    int countAll();
    Optional<GuacamoleUser> findByEntityId(Long entityId);
    Optional<GuacamoleUser> findByUsername(String username);
    List<GuacamoleUser> findTopUsersBySessionCount(int limit);
    List<GuacamoleUser> findUsersWithFailedLogins(int minFailures);
}
