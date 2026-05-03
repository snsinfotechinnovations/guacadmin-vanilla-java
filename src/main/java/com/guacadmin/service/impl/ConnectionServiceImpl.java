package com.guacadmin.service.impl;

import com.guacadmin.dao.GuacamoleConnectionDao;
import com.guacadmin.dao.GuacamoleConnectionHistoryDao;
import com.guacadmin.dao.GuacamoleUserDao;
import com.guacadmin.model.GuacamoleConnection;
import com.guacadmin.model.AuditLog;
import com.guacadmin.service.AuditService;
import com.guacadmin.service.ConnectionService;

import java.util.List;
import java.util.Optional;

public class ConnectionServiceImpl implements ConnectionService {

    private final GuacamoleConnectionDao connectionDao;
    private final GuacamoleConnectionHistoryDao historyDao;
    private final GuacamoleUserDao userDao;
    private final AuditService auditService;

    public ConnectionServiceImpl(GuacamoleConnectionDao connectionDao,
                                  GuacamoleConnectionHistoryDao historyDao,
                                  GuacamoleUserDao userDao,
                                  AuditService auditService) {
        this.connectionDao = connectionDao;
        this.historyDao = historyDao;
        this.userDao = userDao;
        this.auditService = auditService;
    }

    @Override
    public List<GuacamoleConnection> findAll(int page, int pageSize) {
        return connectionDao.findAll(page, pageSize);
    }

    @Override
    public int countAll() {
        return connectionDao.countAll();
    }

    @Override
    public Optional<GuacamoleConnection> findById(Long id) {
        return connectionDao.findById(id);
    }

    @Override
    public List<GuacamoleConnection> findTopByUsage(int limit) {
        return connectionDao.findTopByUsageCount(limit);
    }
}
