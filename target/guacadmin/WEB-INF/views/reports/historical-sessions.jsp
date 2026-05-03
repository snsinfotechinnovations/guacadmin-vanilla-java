<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<c:set var="pageTitle" value="Session History" scope="request"/>
<%@ include file="../admin/header.jsp" %>

<div class="d-flex justify-between align-center mb-2">
    <h2 style="font-size:1.25rem">Session History</h2>
</div>

<%-- Filter form --%>
<div class="card mb-2">
    <div class="card-body">
        <form method="get" action="" style="display:flex;gap:12px;flex-wrap:wrap;align-items:flex-end">
            <div class="form-group" style="margin:0;flex:1;min-width:180px">
                <label>From</label>
                <input type="datetime-local" name="from" class="form-control"
                       value="<c:out value='${param.from}'/>">
            </div>
            <div class="form-group" style="margin:0;flex:1;min-width:180px">
                <label>To</label>
                <input type="datetime-local" name="to" class="form-control"
                       value="<c:out value='${param.to}'/>">
            </div>
            <button type="submit" class="btn btn-primary">Apply Filter</button>
            <a href="?" class="btn btn-outline">Reset</a>
        </form>
    </div>
</div>

<div class="card">
    <div class="card-header">
        <h3>Sessions Found: ${total}</h3>
    </div>
    <div class="table-wrapper">
        <table>
            <thead>
                <tr>
                    <th>User</th>
                    <th>Connection</th>
                    <th>Protocol</th>
                    <th>Remote Host</th>
                    <th>Started</th>
                    <th>Ended</th>
                    <th>Duration</th>
                </tr>
            </thead>
            <tbody>
                <c:choose>
                    <c:when test="${empty sessions}">
                        <tr><td colspan="7" style="text-align:center;padding:40px;color:#64748b;">No sessions found for the selected period</td></tr>
                    </c:when>
                    <c:otherwise>
                        <c:forEach var="s" items="${sessions}">
                            <tr>
                                <td><strong>${s.username}</strong></td>
                                <td>${s.connectionName}</td>
                                <td><span class="badge badge-info">${s.protocol}</span></td>
                                <td>${s.remoteHost}</td>
                                <%-- Fixed LocalDateTime Formatting --%>
                                <td style="white-space:nowrap">
                                    ${s.startDate != null ? s.startDate.toString().replace('T', ' ').substring(0, 16) : '—'}
                                </td>
                                <td style="white-space:nowrap">
                                    <c:choose>
                                        <c:when test="${empty s.endDate}">
                                            <span class="badge badge-success">Active</span>
                                        </c:when>
                                        <c:otherwise>
                                            ${s.endDate.toString().replace('T', ' ').substring(0, 16)}
                                        </c:otherwise>
                                    </c:choose>
                                </td>
                                <td>
                                    <c:choose>
                                        <c:when test="${empty s.durationSeconds}">—</c:when>
                                        <c:otherwise>
                                            <c:set var="d" value="${s.durationSeconds}"/>
                                            <c:choose>
                                                <c:when test="${d >= 3600}">${String.format("%.1f", d / 3600.0)}h</c:when>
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

    <div class="card-body">
        <div class="pagination">
            <c:if test="${page > 1}">
                <a href="?page=${page - 1}&from=${param.from}&to=${param.to}">‹ Prev</a>
            </c:if>
            <span class="active">${page}</span>
            <c:if test="${page * pageSize < total}">
                <a href="?page=${page + 1}&from=${param.from}&to=${param.to}">Next ›</a>
            </c:if>
            <span class="text-muted" style="margin-left:8px;font-size:12px">
                <%-- Fixed Math.min Ambiguity --%>
                Showing ${(page - 1) * pageSize + 1}–${(page * pageSize) > total ? total : (page * pageSize)} of ${total}
            </span>
        </div>
    </div>
</div>

<%@ include file="../admin/footer.jsp" %>