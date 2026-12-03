<%@ include file="/WEB-INF/views/fragments/header.jspf" %>
<h1>All orders</h1>
<c:if test="${empty orders}"><p class="muted">No orders yet.</p></c:if>
<c:if test="${not empty orders}">
<table>
    <tr><th>#</th><th>Customer</th><th>Date</th><th>Status</th><th>Total</th><th></th></tr>
    <c:forEach var="o" items="${orders}">
    <tr><td>${o.orderId}</td>
        <td><c:out value="${o.userName}"/></td>
        <td>${o.orderDate} ${o.orderTime}</td>
        <td><span class="badge">${o.orderStatus}</span></td>
        <td>RM <fmt:formatNumber value="${o.totalAmount}" minFractionDigits="2" maxFractionDigits="2"/></td>
        <td><a href="${pageContext.request.contextPath}/admin/orders?id=${o.orderId}">Manage</a></td></tr>
    </c:forEach>
</table>
</c:if>
<%@ include file="/WEB-INF/views/fragments/footer.jspf" %>
