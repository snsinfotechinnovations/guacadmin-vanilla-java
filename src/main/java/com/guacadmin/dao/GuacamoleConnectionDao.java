package com.guacadmin.dao;

import com.guacadmin.model.GuacamoleConnection;
import java.util.List;
import java.util.Optional;

public interface GuacamoleConnectionDao {
    List<GuacamoleConnection> findAll(int page, int pageSize);
    int countAll();
    Optional<GuacamoleConnection> findById(Long connectionId);
    List<GuacamoleConnection> findTopByUsageCount(int limit);
    List<GuacamoleConnection> findByProtocol(String protocol);
}
