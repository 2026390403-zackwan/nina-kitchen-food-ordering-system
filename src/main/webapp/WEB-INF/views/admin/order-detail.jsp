<%@ include file="/WEB-INF/views/fragments/header.jspf" %>
<h1>Order #${order.orderId}</h1>
<div class="card">
    <p><strong>Customer:</strong> <c:out value="${order.userName}"/></p>
    <p><strong>Placed:</strong> ${order.orderDate} ${order.orderTime}</p>
    <p><strong>Deliver to:</strong> <c:out value="${order.deliveryAddress}"/></p>
    <p><strong>Payment method:</strong> ${order.payment.paymentMethod}</p>
    <form class="inline" method="post" action="${pageContext.request.contextPath}/admin/orders">
        <input type="hidden" name="orderId" value="${order.orderId}">
        <label>Order status</label>
        <select name="orderStatus">
            <c:forEach var="s" items="${['PENDING','CONFIRMED','PREPARING','COMPLETED','CANCELLED']}">
                <option value="${s}" ${order.orderStatus == s ? 'selected' : ''}>${s}</option>
            </c:forEach>
        </select>
        <label>Payment status</label>
        <select name="paymentStatus">
            <c:forEach var="s" items="${['PENDING','PAID','FAILED','REFUNDED']}">
                <option value="${s}" ${order.payment.paymentStatus == s ? 'selected' : ''}>${s}</option>
            </c:forEach>
        </select>
        <button type="submit">Update</button>
    </form>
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
<p><a href="${pageContext.request.contextPath}/admin/orders">&larr; All orders</a></p>
<%@ include file="/WEB-INF/views/fragments/footer.jspf" %>
