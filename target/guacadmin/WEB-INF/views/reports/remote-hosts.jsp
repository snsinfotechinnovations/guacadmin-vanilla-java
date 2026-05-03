<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<%@ taglib uri="jakarta.tags.fmt" prefix="fmt" %>
<c:set var="pageTitle" value="Remote Hosts" scope="request"/>
<%@ include file="../admin/header.jsp" %>

<div class="d-flex justify-between align-center mb-2">
    <h2 style="font-size:1.25rem">Remote Host Access Report</h2>
</div>

<div class="card">
    <div class="card-header">
        <h3>Sessions by Remote Host (Most Recent 200)</h3>
    </div>
    <div class="table-wrapper">
        <table>
            <thead>
                <tr>
                    <th>Remote Host / IP</th>
                    <th>User</th>
                    <th>Connection</th>
                    <th>Protocol</th>
                    <th>Session Start</th>
                    <th>Session End</th>
                </tr>
            </thead>
            <tbody>
                <c:choose>
                    <c:when test="${empty remoteHosts}">
                        <tr><td colspan="6" style="text-align:center;padding:40px;color:#64748b;">No remote host data available</td></tr>
                    </c:when>
                    <c:otherwise>
                        <c:forEach var="s" items="${remoteHosts}">
                            <tr>
                                <td><code style="font-size:12px;background:#f1f5f9;padding:2px 6px;border-radius:4px">${s.remoteHost}</code></td>
                                <td><strong>${s.username}</strong></td>
                                <td>${s.connectionName}</td>
                                <td><span class="badge badge-info">${s.protocol}</span></td>
                                <td style="white-space:nowrap">
                                    <fmt:formatDate value="${s.startDate}" pattern="MMM dd yyyy, HH:mm"/>
                                </td>
                                <td style="white-space:nowrap">
                                    <c:choose>
                                        <c:when test="${empty s.endDate}"><span class="badge badge-success">Active</span></c:when>
                                        <c:otherwise><fmt:formatDate value="${s.endDate}" pattern="MMM dd yyyy, HH:mm"/></c:otherwise>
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
