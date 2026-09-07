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
        <c:set var="lastSection" value=""/>
        <c:forEach var="page" items="${requestScope.allowedPages}">
            <c:if test="${page.section != lastSection}">
                <div class="sidebar-section">${page.section}</div>
                <c:set var="lastSection" value="${page.section}"/>
            </c:if>
            <a href="<%= ctx %>${page.route}"
               class="${pageContext.request.servletPath == page.route ? 'active' : ''}">${page.label}</a>
        </c:forEach>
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
