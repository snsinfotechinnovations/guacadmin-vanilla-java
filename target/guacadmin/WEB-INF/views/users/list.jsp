<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<c:set var="pageTitle" value="Manage Users" scope="request"/>
<%@ include file="../admin/header.jsp" %>

<div class="d-flex justify-between align-center mb-2">
    <h2 style="font-size:1.25rem">Admin Users (${totalUsers})</h2>
    <a href="${pageContext.request.contextPath}/admin/users/create" class="btn btn-primary">+ New User</a>
</div>

<c:if test="${not empty error}"><div class="alert alert-danger">${error}</div></c:if>
<c:if test="${not empty param.success}"><div class="alert alert-success">Action completed successfully.</div></c:if>

<div class="card">
    <div class="table-wrapper">
        <table>
            <thead>
                <tr>
                    <th>Username</th>
                    <th>Email</th>
                    <th>Role</th>
                    <th>Status</th>
                    <th>Last Login</th>
                    <th>Created</th>
                    <th>Actions</th>
                </tr>
            </thead>
            <tbody>
                <c:choose>
                    <c:when test="${empty users}">
                        <tr><td colspan="7" style="text-align:center;padding:32px;color:#64748b;">No users found</td></tr>
                    </c:when>
                    <c:otherwise>
                        <c:forEach var="u" items="${users}">
                            <tr>
                                <td><strong>${u.username}</strong></td>
                                <td>${u.email}</td>
                                <td>
                                    <c:choose>
                                        <c:when test="${u.role == 'ADMIN'}"><span class="badge badge-danger">ADMIN</span></c:when>
                                        <c:when test="${u.role == 'AUDITOR'}"><span class="badge badge-warning">AUDITOR</span></c:when>
                                        <c:otherwise><span class="badge badge-gray">USER</span></c:otherwise>
                                    </c:choose>
                                </td>
                                <td>
                                    <c:choose>
                                        <c:when test="${u.accountLocked}"><span class="badge badge-danger">Locked</span></c:when>
                                        <c:when test="${!u.enabled}"><span class="badge badge-gray">Disabled</span></c:when>
                                        <c:otherwise><span class="badge badge-success">Active</span></c:otherwise>
                                    </c:choose>
                                </td>
                                <td class="text-muted">
                                    <c:choose>
                                        <c:when test="${not empty u.lastLogin}">
                                            ${u.lastLogin.toString().replace('T', ' ').substring(0, 16)}
                                        </c:when>
                                        <c:otherwise>Never</c:otherwise>
                                    </c:choose>
                                </td>
                                <td class="text-muted">
                                    ${u.createdAt != null ? u.createdAt.toLocalDate() : ''}
                                </td>
                                <td>
                                    <div class="d-flex gap-2">
                                        <a href="${pageContext.request.contextPath}/admin/users/edit/${u.id}" class="btn btn-outline btn-sm">Edit</a>
                                        <c:choose>
                                            <c:when test="${u.accountLocked}">
                                                <form method="post" action="${pageContext.request.contextPath}/admin/users/unlock/${u.id}" style="display:inline">
                                                    <button type="submit" class="btn btn-success btn-sm">Unlock</button>
                                                </form>
                                            </c:when>
                                            <c:otherwise>
                                                <form method="post" action="${pageContext.request.contextPath}/admin/users/lock/${u.id}" style="display:inline">
                                                    <button type="submit" class="btn btn-warning btn-sm">Lock</button>
                                                </form>
                                            </c:otherwise>
                                        </c:choose>
                                        <form method="post" action="${pageContext.request.contextPath}/admin/users/delete/${u.id}" style="display:inline"
                                              onsubmit="return confirm('Delete user ${u.username}?')">
                                            <button type="submit" class="btn btn-danger btn-sm">Delete</button>
                                        </form>
                                    </div>
                                </td>
                            </tr>
                        </c:forEach>
                    </c:otherwise>
                </c:choose>
            </tbody>
        </table>
    </div>
    <div class="card-body">
        <div class="pagination">
            <c:if test="${page > 1}">
                <a href="?page=${page - 1}">‹ Prev</a>
            </c:if>
            <span class="active">${page}</span>
            <c:if test="${page * pageSize < totalUsers}">
                <a href="?page=${page + 1}">Next ›</a>
            </c:if>
        </div>
    </div>
</div>

<%@ include file="../admin/footer.jsp" %>