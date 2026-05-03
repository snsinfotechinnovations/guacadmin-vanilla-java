<%@ page contentType="text/html;charset=UTF-8" isErrorPage="true" %>
<!DOCTYPE html>
<html lang="en">
<head><meta charset="UTF-8"><title>500 Internal Error</title>
<link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css"></head>
<body class="auth-page">
<div class="auth-card" style="text-align:center">
    <h1 style="font-size:4rem;color:#fca5a5;font-weight:700">500</h1>
    <h2>Internal Server Error</h2>
    <p class="text-muted mt-1">
        ${not empty requestScope.errorMessage ? requestScope.errorMessage : 'An unexpected error occurred. Please contact your administrator.'}
    </p>
    <a href="${pageContext.request.contextPath}/admin/dashboard" class="btn btn-primary mt-2">Go to Dashboard</a>
</div>
</body></html>
