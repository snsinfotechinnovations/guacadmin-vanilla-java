<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<%@ taglib uri="jakarta.tags.fmt" prefix="fmt" %>
<c:set var="pageTitle" value="Active Sessions" scope="request"/>
<%@ include file="../admin/header.jsp" %>

<div class="d-flex justify-between align-center mb-2">
    <h2 style="font-size:1.25rem">Active Sessions (${activeSessions.size()})</h2>
    <button onclick="location.reload()" class="btn btn-outline btn-sm">↻ Refresh</button>
</div>

<div class="card">
    <div class="table-wrapper">
        <table>
            <thead>
                <tr>
                    <th>User</th>
                    <th>Connection</th>
                    <th>Protocol</th>
                    <th>Remote Host</th>
                    <th>Started</th>
                    <th>Duration</th>
                </tr>
            </thead>
            <tbody>
                <c:choose>
                    <c:when test="${empty activeSessions}">
                        <tr><td colspan="6" style="text-align:center;padding:40px;color:#64748b;">No active sessions at this time</td></tr>
                    </c:when>
                    <c:otherwise>
                        <c:forEach var="s" items="${activeSessions}">
                            <tr>
                                <td><strong>${s.username}</strong></td>
                                <td>${s.connectionName}</td>
                                <td><span class="badge badge-info">${s.protocol}</span></td>
                                <td>${s.remoteHost}</td>
                                <td><fmt:formatDate value="${s.startDate}" pattern="MMM dd yyyy, HH:mm"/></td>
                                <td class="text-muted">Active</td>
                            </tr>
                        </c:forEach>
                    </c:otherwise>
                </c:choose>
            </tbody>
        </table>
    </div>
</div>

<%@ include file="../admin/footer.jsp" %>
