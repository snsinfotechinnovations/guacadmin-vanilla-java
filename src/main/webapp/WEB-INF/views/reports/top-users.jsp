<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<%@ taglib uri="jakarta.tags.fmt" prefix="fmt" %>
<c:set var="pageTitle" value="Top Users" scope="request"/>
<%@ include file="../admin/header.jsp" %>

<div class="d-flex justify-between align-center mb-2">
    <h2 style="font-size:1.25rem">Top Users by Session Count</h2>
</div>

<div class="card">
    <div class="card-header">
        <h3>Most Active Guacamole Users</h3>
    </div>
    <div class="table-wrapper">
        <table>
            <thead>
                <tr>
                    <th>#</th>
                    <th>Username</th>
                    <th>Full Name</th>
                    <th>Email</th>
                    <th>Organization</th>
                    <th>Status</th>
                    <th>Valid Until</th>
                </tr>
            </thead>
            <tbody>
                <c:choose>
                    <c:when test="${empty topUsers}">
                        <tr><td colspan="7" style="text-align:center;padding:40px;color:#64748b;">No user data available</td></tr>
                    </c:when>
                    <c:otherwise>
                        <c:forEach var="u" items="${topUsers}" varStatus="loop">
                            <tr>
                                <td class="text-muted">${loop.index + 1}</td>
                                <td><strong>${u.username}</strong></td>
                                <td>${u.fullName}</td>
                                <td>${u.email}</td>
                                <td>${u.organization}</td>
                                <td>
                                    <c:choose>
                                        <c:when test="${u.disabled}"><span class="badge badge-danger">Disabled</span></c:when>
                                        <c:when test="${u.expired}"><span class="badge badge-warning">Expired</span></c:when>
                                        <c:otherwise><span class="badge badge-success">Active</span></c:otherwise>
                                    </c:choose>
                                </td>
                                <td class="text-muted">
                                    <c:choose>
                                        <c:when test="${empty u.validUntil}">No expiry</c:when>
                                        <c:otherwise><fmt:formatDate value="${u.validUntil}" pattern="MMM dd yyyy"/></c:otherwise>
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
