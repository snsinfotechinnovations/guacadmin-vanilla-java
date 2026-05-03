<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<%@ taglib uri="jakarta.tags.fmt" prefix="fmt" %>
<c:set var="pageTitle" value="After-Hours Access" scope="request"/>
<%@ include file="../admin/header.jsp" %>

<div class="d-flex justify-between align-center mb-2">
    <h2 style="font-size:1.25rem">After-Hours Access Report</h2>
</div>

<div class="alert alert-warning">
    ⏰ This report shows sessions started <strong>outside business hours (08:00–18:00)</strong>. Review these for any unauthorised or unexpected access.
</div>

<div class="stat-grid mb-2" style="grid-template-columns:repeat(auto-fill,minmax(160px,1fr))">
    <div class="stat-card warning">
        <div class="stat-label">After-Hours Events</div>
        <div class="stat-value">${afterHoursSessions.size()}</div>
    </div>
</div>

<div class="card">
    <div class="card-header">
        <h3>Sessions Outside 08:00–18:00</h3>
    </div>
    <div class="table-wrapper">
        <table>
            <thead>
                <tr>
                    <th>User</th>
                    <th>Connection</th>
                    <th>Protocol</th>
                    <th>Remote Host</th>
                    <th>Start Time</th>
                    <th>End Time</th>
                    <th>Duration</th>
                </tr>
            </thead>
            <tbody>
                <c:choose>
                    <c:when test="${empty afterHoursSessions}">
                        <tr><td colspan="7" style="text-align:center;padding:40px;color:#64748b;">✅ No after-hours access events detected</td></tr>
                    </c:when>
                    <c:otherwise>
                        <c:forEach var="s" items="${afterHoursSessions}">
                            <tr>
                                <td><strong>${s.username}</strong></td>
                                <td>${s.connectionName}</td>
                                <td><span class="badge badge-info">${s.protocol}</span></td>
                                <td>${s.remoteHost}</td>
                                <td style="white-space:nowrap">
                                    <span class="text-warning" style="font-weight:600">
                                        <fmt:formatDate value="${s.startDate}" pattern="MMM dd yyyy, HH:mm"/>
                                    </span>
                                </td>
                                <td style="white-space:nowrap">
                                    <c:choose>
                                        <c:when test="${empty s.endDate}"><span class="badge badge-success">Active</span></c:when>
                                        <c:otherwise><fmt:formatDate value="${s.endDate}" pattern="MMM dd yyyy, HH:mm"/></c:otherwise>
                                    </c:choose>
                                </td>
                                <td>
                                    <c:choose>
                                        <c:when test="${empty s.durationSeconds}">—</c:when>
                                        <c:otherwise>
                                            <c:set var="d" value="${s.durationSeconds}"/>
                                            <c:choose>
                                                <c:when test="${d >= 3600}">${d / 3600}h ${(d % 3600) / 60}m</c:when>
                                                <c:when test="${d >= 60}">${d / 60}m ${d % 60}s</c:when>
                                                <c:otherwise>${d}s</c:otherwise>
                                            </c:choose>
                                        </c:otherwise>
                                    </c:choose>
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
