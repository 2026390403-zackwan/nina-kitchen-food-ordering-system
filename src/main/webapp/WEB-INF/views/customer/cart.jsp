<%@ include file="/WEB-INF/views/fragments/header.jspf" %>
<h1>Your cart</h1>
<c:choose>
<c:when test="${empty cartItems}">
    <p class="muted">Your cart is empty. <a href="${pageContext.request.contextPath}/menu">Browse the menu</a></p>
</c:when>
<c:otherwise>
<table>
    <tr><th>Item</th><th>Price</th><th>Qty</th><th>Subtotal</th><th></th></tr>
    <c:forEach var="i" items="${cartItems}">
    <tr>
        <td><c:out value="${i.product.productName}"/></td>
        <td>RM <fmt:formatNumber value="${i.product.currentUnitPrice}" minFractionDigits="2" maxFractionDigits="2"/></td>
        <td>
            <form class="inline" method="post" action="${pageContext.request.contextPath}/cart">
                <input type="hidden" name="action" value="update">
                <input type="hidden" name="productId" value="${i.product.productId}">
                <input type="number" name="quantity" value="${i.quantity}" min="0" max="${i.product.stockQuantity}">
                <button class="secondary" type="submit">Update</button>
            </form>
        </td>
        <td>RM <fmt:formatNumber value="${i.subtotal}" minFractionDigits="2" maxFractionDigits="2"/></td>
        <td>
            <form method="post" action="${pageContext.request.contextPath}/cart">
                <input type="hidden" name="action" value="remove">
                <input type="hidden" name="productId" value="${i.product.productId}">
                <button class="danger" type="submit">Remove</button>
            </form>
        </td>
    </tr>
    </c:forEach>
</table>
<p class="total"><strong>Total: RM <fmt:formatNumber value="${cartTotal}" minFractionDigits="2" maxFractionDigits="2"/></strong></p>
<a class="btn" href="${pageContext.request.contextPath}/checkout">Proceed to checkout</a>
</c:otherwise>
</c:choose>
<%@ include file="/WEB-INF/views/fragments/footer.jspf" %>
