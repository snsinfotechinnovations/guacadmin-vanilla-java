<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<%
    String currentUser = (String) session.getAttribute("loggedInUser");
    String currentRole = (String) session.getAttribute("userRole");
    String ctx = request.getContextPath();
    String path = request.getServletPath();
%>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>${pageTitle} – Guacamole Admin</title>
    <link rel="stylesheet" href="<%= ctx %>/css/style.css">
</head>
<body>
<div class="layout">

<!-- Sidebar -->
<aside class="sidebar">
    <div class="sidebar-header">
        <h2>Guacamole Admin</h2>
        <small><%= currentRole %></small>
    </div>
    <nav class="sidebar-nav">
        <div class="sidebar-section">Main</div>
        <a href="<%= ctx %>/admin/dashboard" class="<%= path.contains("dashboard") ? "active" : "" %>">
            <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><rect x="3" y="3" width="7" height="7"/><rect x="14" y="3" width="7" height="7"/><rect x="3" y="14" width="7" height="7"/><rect x="14" y="14" width="7" height="7"/></svg>
            Dashboard
        </a>

        <div class="sidebar-section">Users</div>
        <a href="<%= ctx %>/admin/users" class="<%= path.contains("/users") ? "active" : "" %>">
            <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><path d="M17 21v-2a4 4 0 0 0-4-4H5a4 4 0 0 0-4 4v2"/><circle cx="9" cy="7" r="4"/><path d="M23 21v-2a4 4 0 0 0-3-3.87"/><path d="M16 3.13a4 4 0 0 1 0 7.75"/></svg>
            Manage Users
        </a>

        <div class="sidebar-section">Reports</div>
        <a href="<%= ctx %>/admin/reports/sessions/active">Active Sessions</a>
        <a href="<%= ctx %>/admin/reports/sessions/historical">Session History</a>
        <a href="<%= ctx %>/admin/reports/sessions/concurrent">Concurrent Sessions</a>
        <a href="<%= ctx %>/admin/reports/users/top">Top Users</a>
        <a href="<%= ctx %>/admin/reports/connections/top">Top Connections</a>
        <a href="<%= ctx %>/admin/reports/remote-hosts">Remote Hosts</a>

        <div class="sidebar-section">Security</div>
        <a href="<%= ctx %>/admin/reports/security/after-hours">After-Hours Access</a>
        <a href="<%= ctx %>/admin/reports/security/suspicious">Suspicious Activity</a>
        <a href="<%= ctx %>/admin/audit" class="<%= path.contains("audit") ? "active" : "" %>">Audit Log</a>
    </nav>
    <div class="sidebar-footer">
        Logged in as <strong><%= currentUser %></strong><br>
        <a href="<%= ctx %>/logout">Sign out</a>
    </div>
</aside>

<!-- Main content -->
<div class="main-content">
    <div class="topbar">
        <span class="topbar-title">${pageTitle}</span>
        <details class="topbar-user-menu">
            <summary class="topbar-user">
                <span><%= currentUser %></span>
                <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" aria-hidden="true">
                    <path d="m6 9 6 6 6-6"/>
                </svg>
            </summary>
            <div class="topbar-user-dropdown">
                <a href="<%= ctx %>/logout">Sign out</a>
            </div>
        </details>
    </div>
    <div class="page-content">
