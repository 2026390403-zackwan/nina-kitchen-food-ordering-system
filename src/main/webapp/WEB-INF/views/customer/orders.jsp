<%@ include file="/WEB-INF/views/fragments/header.jspf" %>
<h1>My orders</h1>
<c:if test="${empty orders}"><p class="muted">You have not placed any orders yet.</p></c:if>
<c:if test="${not empty orders}">
<table>
    <tr><th>#</th><th>Date</th><th>Status</th><th>Total</th><th></th></tr>
    <c:forEach var="o" items="${orders}">
    <tr><td>${o.orderId}</td><td>${o.orderDate} ${o.orderTime}</td>
        <td><span class="badge">${o.orderStatus}</span></td>
        <td>RM <fmt:formatNumber value="${o.totalAmount}" minFractionDigits="2" maxFractionDigits="2"/></td>
        <td><a href="${pageContext.request.contextPath}/orders?id=${o.orderId}">View</a></td></tr>
    </c:forEach>
</table>
</c:if>
<%@ include file="/WEB-INF/views/fragments/footer.jspf" %>
