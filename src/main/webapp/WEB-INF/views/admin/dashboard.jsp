<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<%@ taglib uri="jakarta.tags.fmt" prefix="fmt" %>
<c:set var="pageTitle" value="Dashboard" scope="request"/>
<%@ include file="header.jsp" %>

<%-- Stat cards --%>
<div class="stat-grid">
    <div class="stat-card info">
        <div class="stat-label">Active Sessions</div>
        <div class="stat-value">${summary.activeSessions}</div>
    </div>
    <div class="stat-card">
        <div class="stat-label">Guacamole Users</div>
        <div class="stat-value">${summary.totalGuacamoleUsers}</div>
    </div>
    <div class="stat-card">
        <div class="stat-label">Connections</div>
        <div class="stat-value">${summary.totalConnections}</div>
    </div>
    <div class="stat-card success">
        <div class="stat-label">Sessions (24h)</div>
        <div class="stat-value">${summary.sessionsLast24h}</div>
    </div>
    <div class="stat-card warning">
        <div class="stat-label">After-Hours</div>
        <div class="stat-value">${summary.afterHoursCount}</div>
    </div>
    <div class="stat-card danger">
        <div class="stat-label">Suspicious Users</div>
        <div class="stat-value">${summary.suspiciousUserCount}</div>
    </div>
</div>

<%-- Alerts row --%>
<c:if test="${summary.suspiciousUserCount > 0}">
    <div class="alert alert-danger">
        ⚠️ <strong>${summary.suspiciousUserCount}</strong> user(s) flagged for suspicious activity.
        <a href="${pageContext.request.contextPath}/admin/reports/security/suspicious">View details →</a>
    </div>
</c:if>
<c:if test="${summary.afterHoursCount > 0}">
    <div class="alert alert-warning">
        🕐 <strong>${summary.afterHoursCount}</strong> after-hours access event(s) detected.
        <a href="${pageContext.request.contextPath}/admin/reports/security/after-hours">View details →</a>
    </div>
</c:if>

<%-- Active Sessions Table --%>
<div class="card">
    <div class="card-header">
        <h3>Active Sessions</h3>
        <a href="${pageContext.request.contextPath}/admin/reports/sessions/active" class="btn btn-outline btn-sm">View All</a>
    </div>
    <div class="card-body" style="padding:0">
        <div class="table-wrapper">
            <table>
                <thead>
                    <tr>
                        <th>User</th>
                        <th>Connection</th>
                        <th>Protocol</th>
                        <th>Remote Host</th>
                        <th>Started</th>
                    </tr>
                </thead>
                <tbody>
                    <c:choose>
                        <c:when test="${empty activeSessions}">
                            <tr><td colspan="5" style="text-align:center;padding:32px;color:#64748b;">No active sessions</td></tr>
                        </c:when>
                        <c:otherwise>
                            <c:forEach var="s" items="${activeSessions}">
                                <tr>
                                    <td><strong>${s.username}</strong></td>
                                    <td>${s.connectionName}</td>
                                    <td><span class="badge badge-info">${s.protocol}</span></td>
                                    <td>${s.remoteHost}</td>
                                    <td><fmt:formatDate value="${s.startDate}" pattern="MMM dd, HH:mm"/></td>
                                </tr>
                            </c:forEach>
                        </c:otherwise>
                    </c:choose>
                </tbody>
            </table>
        </div>
    </div>
</div>

<%-- Quick Links --%>
<div class="mt-3" style="display:grid;grid-template-columns:repeat(auto-fill,minmax(200px,1fr));gap:12px;">
    <a href="${pageContext.request.contextPath}/admin/reports/sessions/historical" class="card" style="padding:16px;display:block;text-decoration:none;">
        <div style="font-weight:600;margin-bottom:4px;">Session History</div>
        <div class="text-muted">Historical connection logs</div>
    </a>
    <a href="${pageContext.request.contextPath}/admin/reports/users/top" class="card" style="padding:16px;display:block;text-decoration:none;">
        <div style="font-weight:600;margin-bottom:4px;">Top Users</div>
        <div class="text-muted">Most active Guacamole users</div>
    </a>
    <a href="${pageContext.request.contextPath}/admin/reports/connections/top" class="card" style="padding:16px;display:block;text-decoration:none;">
        <div style="font-weight:600;margin-bottom:4px;">Top Connections</div>
        <div class="text-muted">Most used connections</div>
    </a>
    <a href="${pageContext.request.contextPath}/admin/audit" class="card" style="padding:16px;display:block;text-decoration:none;">
        <div style="font-weight:600;margin-bottom:4px;">Audit Log</div>
        <div class="text-muted">All administrative actions</div>
    </a>
</div>

<%@ include file="footer.jsp" %>
