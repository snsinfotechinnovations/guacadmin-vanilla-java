<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<%@ taglib uri="jakarta.tags.fmt" prefix="fmt" %>
<c:set var="pageTitle" value="Concurrent Sessions" scope="request"/>
<%@ include file="../admin/header.jsp" %>

<div class="d-flex justify-between align-center mb-2">
    <h2 style="font-size:1.25rem">Concurrent Sessions (Right Now)</h2>
    <button onclick="location.reload()" class="btn btn-outline btn-sm">↻ Refresh</button>
</div>

<div class="stat-grid mb-2" style="grid-template-columns:repeat(auto-fill,minmax(160px,1fr))">
    <div class="stat-card info">
        <div class="stat-label">Total Concurrent</div>
        <div class="stat-value">${concurrentSessions.size()}</div>
    </div>
</div>

<div class="card">
    <div class="card-header">
        <h3>All Sessions Active at This Moment</h3>
    </div>
    <div class="table-wrapper">
        <table>
            <thead>
                <tr>
                    <th>User</th>
                    <th>Connection</th>
                    <th>Protocol</th>
                    <th>Remote Host</th>
                    <th>Session Started</th>
                </tr>
            </thead>
            <tbody>
                <c:choose>
                    <c:when test="${empty concurrentSessions}">
                        <tr><td colspan="5" style="text-align:center;padding:40px;color:#64748b;">No concurrent sessions at this time</td></tr>
                    </c:when>
                    <c:otherwise>
                        <c:forEach var="s" items="${concurrentSessions}">
                            <tr>
                                <td><strong>${s.username}</strong></td>
                                <td>${s.connectionName}</td>
                                <td><span class="badge badge-info">${s.protocol}</span></td>
                                <td>${s.remoteHost}</td>
                                <td style="white-space:nowrap">
                                    <fmt:formatDate value="${s.startDate}" pattern="MMM dd yyyy, HH:mm:ss"/>
                                </td>
                            </tr>
                        </c:forEach>
                    </c:otherwise>
                </c:choose>
            </tbody>
        </table>
    </div>
</div>

<%@ include file="../admin/footer.jsp" %>
