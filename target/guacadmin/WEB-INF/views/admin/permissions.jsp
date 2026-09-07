<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<c:set var="pageTitle" value="Page Access" scope="request"/>
<%@ include file="header.jsp" %>

<div class="d-flex justify-between align-center mb-2">
    <div>
        <h2 style="font-size:1.25rem">Page Access</h2>
        <p class="text-muted mt-1">Choose which roles can view each page.</p>
    </div>
</div>

<c:if test="${param.saved == 'true'}"><div class="alert alert-success">Page access settings saved.</div></c:if>

<form method="post" action="${pageContext.request.contextPath}/admin/permissions">
    <div class="card">
        <div class="table-wrapper">
            <table class="permission-table">
                <thead>
                    <tr>
                        <th>Page</th>
                        <c:forEach var="role" items="${permissionRoles}">
                            <th class="permission-role">${role}</th>
                        </c:forEach>
                    </tr>
                </thead>
                <tbody>
                    <c:forEach var="page" items="${permissionPages}">
                        <tr>
                            <td>
                                <strong>${page.label}</strong>
                                <small class="permission-route">${page.route}</small>
                            </td>
                            <c:forEach var="role" items="${permissionRoles}">
                                <td class="permission-cell">
                                    <input type="checkbox" name="permission_${page.key}_${role}"
                                           <c:if test="${permissionMatrix[page.key].contains(role)}">checked</c:if>
                                           <c:if test="${page.key == 'PERMISSIONS' && role == 'ADMIN'}">disabled checked</c:if>>
                                </td>
                            </c:forEach>
                        </tr>
                    </c:forEach>
                </tbody>
            </table>
        </div>
        <div class="card-body">
            <button type="submit" class="btn btn-primary">Save Page Access</button>
        </div>
    </div>
</form>

<%@ include file="footer.jsp" %>
