<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<c:set var="pageTitle" value="${empty editUser ? 'Create User' : 'Edit User'}" scope="request"/>
<%@ include file="../admin/header.jsp" %>

<div class="mb-2">
    <a href="${pageContext.request.contextPath}/admin/users" class="btn btn-outline btn-sm">← Back to Users</a>
</div>

<div class="card" style="max-width:540px">
    <div class="card-header">
        <h3>${empty editUser ? 'Create New User' : 'Edit User: '.concat(editUser.username)}</h3>
    </div>
    <div class="card-body">
        <c:if test="${not empty error}"><div class="alert alert-danger">${error}</div></c:if>

        <form method="post" action="${pageContext.request.contextPath}/admin/users${empty editUser ? '/create' : '/edit/'.concat(editUser.id)}">
            <c:if test="${empty editUser}">
                <div class="form-group">
                    <label for="username">Username *</label>
                    <input type="text" id="username" name="username" class="form-control"
                           required minlength="3" maxlength="64" autocomplete="off">
                </div>
            </c:if>

            <div class="form-group">
                <label for="email">Email *</label>
                <input type="email" id="email" name="email" class="form-control"
                       required value="${editUser.email}" autocomplete="off">
            </div>

            <c:if test="${empty editUser}">
                <div class="form-group">
                    <label for="password">Password *</label>
                    <input type="password" id="password" name="password" class="form-control"
                           required minlength="8" autocomplete="new-password">
                    <small class="text-muted">Minimum 8 characters</small>
                </div>
            </c:if>

            <div class="form-group">
                <label for="role">Role *</label>
                <select id="role" name="role" class="form-control" required>
                    <option value="USER"    ${editUser.role == 'USER'    ? 'selected' : ''}>User</option>
                    <option value="AUDITOR" ${editUser.role == 'AUDITOR' ? 'selected' : ''}>Auditor</option>
                    <option value="ADMIN"   ${editUser.role == 'ADMIN'   ? 'selected' : ''}>Admin</option>
                </select>
            </div>

            <c:if test="${not empty editUser}">
                <div class="form-group">
                    <label>
                        <input type="checkbox" name="enabled" ${editUser.enabled ? 'checked' : ''}>
                        Account enabled
                    </label>
                </div>
            </c:if>

            <div class="d-flex gap-2">
                <button type="submit" class="btn btn-primary">
                    ${empty editUser ? 'Create User' : 'Save Changes'}
                </button>
                <a href="${pageContext.request.contextPath}/admin/users" class="btn btn-outline">Cancel</a>
            </div>
        </form>
    </div>
</div>

<%@ include file="../admin/footer.jsp" %>
