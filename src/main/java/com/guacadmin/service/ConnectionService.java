package com.guacadmin.service;

import com.guacadmin.model.GuacamoleConnection;
import java.util.List;
import java.util.Optional;

public interface ConnectionService {
    List<GuacamoleConnection> findAll(int page, int pageSize);
    int countAll();
    Optional<GuacamoleConnection> findById(Long id);
    List<GuacamoleConnection> findTopByUsage(int limit);
}
