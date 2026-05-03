<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<c:set var="pageTitle" value="Suspicious Activity" scope="request"/>
<%@ include file="../admin/header.jsp" %>

<div class="d-flex justify-between align-center mb-2">
    <h2 style="font-size:1.25rem">Suspicious Activity Report</h2>
</div>

<c:if test="${not empty suspiciousUsers || not empty failedLogins || not empty suspiciousActivity}">
    <div class="alert alert-danger">
        🚨 <strong>Security alerts detected.</strong> Review the items below and take action if needed.
    </div>
</c:if>

<%-- Suspicious Users --%>
<div class="card mb-2">
    <div class="card-header">
        <h3>Flagged Users
            <span style="font-size:11px;font-weight:400;color:#64748b;margin-left:8px">
                (20+ sessions in the last 60 minutes)
            </span>
        </h3>
    </div>
    <div class="card-body">
        <c:choose>
            <c:when test="${empty suspiciousUsers}">
                <p class="text-muted">✅ No suspicious users detected at this time.</p>
            </c:when>
            <c:otherwise>
                <div style="display:flex;flex-wrap:wrap;gap:8px">
                    <c:forEach var="u" items="${suspiciousUsers}">
                        <span class="badge badge-danger" style="font-size:13px;padding:6px 14px">${u}</span>
                    </c:forEach>
                </div>
            </c:otherwise>
        </c:choose>
    </div>
</div>

<%-- Failed Login Attempts --%>
<div class="card mb-2">
    <div class="card-header">
        <h3>Recent Failed Login Attempts (Last 100)</h3>
    </div>
    <div class="table-wrapper">
        <table>
            <thead>
                <tr>
                    <th>Timestamp</th>
                    <th>Attempted Username</th>
                    <th>IP Address</th>
                    <th>Details</th>
                </tr>
            </thead>
            <tbody>
                <c:choose>
                    <c:when test="${empty failedLogins}">
                        <tr><td colspan="4" style="text-align:center;padding:32px;color:#64748b;">✅ No failed login attempts on record</td></tr>
                    </c:when>
                    <c:otherwise>
                        <c:forEach var="log" items="${failedLogins}">
                            <tr>
                                <td style="white-space:nowrap">
                                    <%-- Fixed LocalDateTime Formatting --%>
                                    <c:choose>
                                        <c:when test="${not empty log.timestamp}">
                                            ${log.timestamp.toString().replace('T', ' ').substring(0, 19)}
                                        </c:when>
                                        <c:otherwise>—</c:otherwise>
                                    </c:choose>
                                </td>
                                <td><strong>${log.target}</strong></td>
                                <td><code style="font-size:12px;background:#f1f5f9;padding:2px 6px;border-radius:4px">${log.ipAddress}</code></td>
                                <td class="text-muted">${log.details}</td>
                            </tr>
                        </c:forEach>
                    </c:otherwise>
                </c:choose>
            </tbody>
        </table>
    </div>
</div>

<%-- Flagged Events --%>
<div class="card">
    <div class="card-header">
        <h3>Flagged Security Events</h3>
    </div>
    <div class="table-wrapper">
        <table>
            <thead>
                <tr>
                    <th>Timestamp</th>
                    <th>Admin / User</th>
                    <th>Action</th>
                    <th>Target</th>
                    <th>IP Address</th>
                    <th>Details</th>
                </tr>
            </thead>
            <tbody>
                <c:choose>
                    <c:when test="${empty suspiciousActivity}">
                        <tr><td colspan="6" style="text-align:center;padding:32px;color:#64748b;">✅ No flagged security events</td></tr>
                    </c:when>
                    <c:otherwise>
                        <c:forEach var="log" items="${suspiciousActivity}">
                            <tr>
                                <td style="white-space:nowrap">
                                    <%-- Fixed LocalDateTime Formatting --%>
                                    <c:choose>
                                        <c:when test="${not empty log.timestamp}">
                                            ${log.timestamp.toString().replace('T', ' ').substring(0, 19)}
                                        </c:when>
                                        <c:otherwise>—</c:otherwise>
                                    </c:choose>
                                </td>
                                <td><strong>${log.adminUsername}</strong></td>
                                <td>
                                    <c:choose>
                                        <c:when test="${log.action == 'SUSPICIOUS_ACTIVITY'}">
                                            <span class="badge badge-danger">${log.action}</span>
                                        </c:when>
                                        <c:otherwise>
                                            <span class="badge badge-warning">${log.action}</span>
                                        </c:otherwise>
                                    </c:choose>
                                </td>
                                <td>${log.target}</td>
                                <td><code style="font-size:12px;background:#f1f5f9;padding:2px 6px;border-radius:4px">${log.ipAddress}</code></td>
                                <td class="text-muted">${log.details}</td>
                            </tr>
                        </c:forEach>
                    </c:otherwise>
                </c:choose>
            </tbody>
        </table>
    </div>
</div>

<%@ include file="../admin/footer.jsp" %>