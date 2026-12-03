<%@ include file="/WEB-INF/views/fragments/header.jspf" %>
<h1>Order #${order.orderId}</h1>
<div class="card">
    <p><strong>Placed:</strong> ${order.orderDate} ${order.orderTime}</p>
    <p><strong>Status:</strong> <span class="badge">${order.orderStatus}</span></p>
    <p><strong>Deliver to:</strong> <c:out value="${order.deliveryAddress}"/></p>
    <p><strong>Payment:</strong> ${order.payment.paymentMethod}
       <span class="badge">${order.payment.paymentStatus}</span></p>
</div>
<table style="margin-top:16px">
    <tr><th>Item</th><th>Unit price</th><th>Qty</th><th>Subtotal</th></tr>
    <c:forEach var="i" items="${order.items}">
    <tr><td><c:out value="${i.productName}"/></td>
        <td>RM <fmt:formatNumber value="${i.unitPriceAtOrder}" minFractionDigits="2" maxFractionDigits="2"/></td>
        <td>${i.orderQuantity}</td>
        <td>RM <fmt:formatNumber value="${i.subtotal}" minFractionDigits="2" maxFractionDigits="2"/></td></tr>
    </c:forEach>
</table>
<p class="total"><strong>Total: RM <fmt:formatNumber value="${order.totalAmount}" minFractionDigits="2" maxFractionDigits="2"/></strong></p>
<c:if test="${order.orderStatus == 'PENDING'}">
    <form method="post" action="${pageContext.request.contextPath}/orders">
        <input type="hidden" name="orderId" value="${order.orderId}">
        <button class="danger" type="submit">Cancel order</button>
    </form>
</c:if>
<%@ include file="/WEB-INF/views/fragments/footer.jspf" %>
