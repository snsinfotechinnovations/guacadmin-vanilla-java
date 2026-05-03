<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<c:set var="pageTitle" value="Audit Log" scope="request"/>
<%@ include file="header.jsp" %>

<div class="d-flex justify-between align-center mb-2">
    <h2 style="font-size:1.25rem">Audit Log</h2>
</div>

<%-- Filter form --%>
<div class="card mb-2">
    <div class="card-body">
        <form method="get" action="" style="display:flex;gap:12px;flex-wrap:wrap;align-items:flex-end">
            <div class="form-group" style="margin:0;flex:1;min-width:160px">
                <label>From</label>
                <input type="datetime-local" name="from" class="form-control" value="${param.from}">
            </div>
            <div class="form-group" style="margin:0;flex:1;min-width:160px">
                <label>To</label>
                <input type="datetime-local" name="to" class="form-control" value="${param.to}">
            </div>
            <div class="form-group" style="margin:0;flex:1;min-width:160px">
                <label>Action</label>
                <select name="action" class="form-control">
                    <option value="">All Actions</option>
                    <c:forEach var="at" items="${actionTypes}">
                        <option value="${at}" ${param.action == at ? 'selected' : ''}>${at}</option>
                    </c:forEach>
                </select>
            </div>
            <button type="submit" class="btn btn-primary">Filter</button>
            <a href="${pageContext.request.contextPath}/admin/audit" class="btn btn-outline">Clear</a>
        </form>
    </div>
</div>

<%-- Alerts --%>
<c:if test="${not empty param.success}">
    <div class="alert alert-success">Operation completed successfully.</div>
</c:if>

<div class="card">
    <div class="card-header">
        <h3>Audit Entries (${total} total)</h3>
    </div>
    <div class="table-wrapper">
        <table>
            <thead>
                <tr>
                    <th>Timestamp</th>
                    <th>Admin</th>
                    <th>Action</th>
                    <th>Target</th>
                    <th>IP Address</th>
                    <th>Details</th>
                </tr>
            </thead>
            <tbody>
                <c:choose>
                    <c:when test="${empty auditLogs}">
                        <tr><td colspan="6" style="text-align:center;padding:32px;color:#64748b;">No audit entries found</td></tr>
                    </c:when>
                    <c:otherwise>
                        <c:forEach var="log" items="${auditLogs}">
                            <tr>
                                <td style="white-space:nowrap">
                                    <c:choose>
                                        <c:when test="${not empty log.timestamp}">
                                            ${log.timestamp.toString().replace('T', ' ').substring(0, 19)}
                                        </c:when>
                                        <c:otherwise>-</c:otherwise>
                                    </c:choose>
                                </td>
                                <td><strong>${log.adminUsername}</strong></td>
                                <td>
                                    <c:choose>
                                        <c:when test="${log.action == 'LOGIN_FAILURE' || log.action == 'USER_LOCK' || log.action == 'SUSPICIOUS_ACTIVITY'}">
                                            <span class="badge badge-danger">${log.action}</span>
                                        </c:when>
                                        <c:when test="${log.action == 'LOGIN_SUCCESS' || log.action == 'USER_CREATE'}">
                                            <span class="badge badge-success">${log.action}</span>
                                        </c:when>
                                        <c:when test="${log.action == 'AFTER_HOURS_ACCESS'}">
                                            <span class="badge badge-warning">${log.action}</span>
                                        </c:when>
                                        <c:otherwise>
                                            <span class="badge badge-gray">${log.action}</span>
                                        </c:otherwise>
                                    </c:choose>
                                </td>
                                <td>${log.target}</td>
                                <td>${log.ipAddress}</td>
                                <td class="text-muted">${log.details}</td>
                            </tr>
                        </c:forEach>
                    </c:otherwise>
                </c:choose>
            </tbody>
        </table>
    </div>

    <%-- Pagination --%>
    <div class="card-body">
        <div class="pagination">
            <c:if test="${page > 1}">
                <a href="?page=${page - 1}&from=${param.from}&to=${param.to}&action=${param.action}">‹ Prev</a>
            </c:if>
            <span class="active">${page}</span>
            <c:if test="${page * pageSize < total}">
                <a href="?page=${page + 1}&from=${param.from}&to=${param.to}&action=${param.action}">Next ›</a>
            </c:if>
            <span class="text-muted" style="margin-left:8px;font-size:12px">
                Showing ${(page-1)*pageSize+1}–${(page * pageSize) > total ? total : (page * pageSize)} of ${total}
            </span>
        </div>
    </div>
</div>

<%@ include file="footer.jsp" %>