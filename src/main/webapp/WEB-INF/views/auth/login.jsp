<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Login – Guacamole Admin</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body class="auth-page">

<div class="auth-card">
    <div class="auth-logo">
        <svg width="48" height="48" viewBox="0 0 48 48" fill="none" xmlns="http://www.w3.org/2000/svg">
            <rect width="48" height="48" rx="12" fill="#2563eb"/>
            <path d="M14 24C14 18.477 18.477 14 24 14s10 4.477 10 10-4.477 10-10 10-10-4.477-10-10z" stroke="white" stroke-width="2.5" fill="none"/>
            <path d="M24 20v4l3 3" stroke="white" stroke-width="2.5" stroke-linecap="round"/>
        </svg>
        <h1>Guacamole Admin</h1>
    </div>

    <c:if test="${not empty param.logout}">
        <div class="alert alert-success">You have been logged out successfully.</div>
    </c:if>
    <c:if test="${not empty param.reset}">
        <div class="alert alert-success">Password reset successfully. Please log in.</div>
    </c:if>
    <c:if test="${not empty error}">
        <div class="alert alert-danger">${error}</div>
    </c:if>

    <form method="post" action="${pageContext.request.contextPath}/login" autocomplete="off">
        <c:if test="${not empty param.redirect}">
            <input type="hidden" name="redirect" value="${param.redirect}">
        </c:if>
        <div class="form-group">
            <label for="username">Username</label>
            <input type="text" id="username" name="username" class="form-control"
                   required autofocus autocomplete="username" maxlength="128">
        </div>
        <div class="form-group">
            <label for="password">Password</label>
            <input type="password" id="password" name="password" class="form-control"
                   required autocomplete="current-password">
        </div>
        <button type="submit" class="btn btn-primary btn-block">Sign In</button>
    </form>

    <div class="auth-links">
        <a href="${pageContext.request.contextPath}/forgot-password">Forgot password?</a>
    </div>
</div>

</body>
</html>
