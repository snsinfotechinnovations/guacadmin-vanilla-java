<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<%@ taglib uri="jakarta.tags.fmt" prefix="fmt" %>
<c:set var="pageTitle" value="Top Connections" scope="request"/>
<%@ include file="../admin/header.jsp" %>

<div class="d-flex justify-between align-center mb-2">
    <h2 style="font-size:1.25rem">Top Connections by Usage</h2>
</div>

<div class="card">
    <div class="card-header">
        <h3>Most Used Guacamole Connections</h3>
    </div>
    <div class="table-wrapper">
        <table>
            <thead>
                <tr>
                    <th>#</th>
                    <th>Connection Name</th>
                    <th>Protocol</th>
                    <th>Avg Duration</th>
                    <th>Total Usage</th>
                </tr>
            </thead>
            <tbody>
                <c:choose>
                    <c:when test="${empty topConnections}">
                        <tr><td colspan="5" style="text-align:center;padding:40px;color:#64748b;">No connection data available</td></tr>
                    </c:when>
                    <c:otherwise>
                        <c:forEach var="conn" items="${topConnections}" varStatus="loop">
                            <tr>
                                <td class="text-muted">${loop.index + 1}</td>
                                <td><strong>${conn.name}</strong></td>
                                <td><span class="badge badge-info">${conn.protocol}</span></td>
                                <td>
                                    <c:set var="avg" value="${conn.avgDurationSeconds}"/>
                                    <c:choose>
                                        <c:when test="${avg >= 3600}">${Math.round(avg / 3600)}h ${Math.round((avg % 3600) / 60)}m</c:when>
                                        <c:when test="${avg >= 60}">${Math.round(avg / 60)}m ${Math.round(avg % 60)}s</c:when>
                                        <c:when test="${avg > 0}">${Math.round(avg)}s</c:when>
                                        <c:otherwise>—</c:otherwise>
                                    </c:choose>
                                </td>
                                <td>
                                    <c:set var="total" value="${conn.totalUsageSeconds}"/>
                                    <c:choose>
                                        <c:when test="${total >= 3600}">${Math.round(total / 3600)}h ${Math.round((total % 3600) / 60)}m</c:when>
                                        <c:when test="${total >= 60}">${Math.round(total / 60)}m</c:when>
                                        <c:when test="${total > 0}">${total}s</c:when>
                                        <c:otherwise>—</c:otherwise>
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
