<%@ include file="/WEB-INF/views/fragments/header.jspf" %>
<h1>Checkout</h1>
<table>
    <tr><th>Item</th><th>Qty</th><th>Subtotal</th></tr>
    <c:forEach var="i" items="${cartItems}">
    <tr><td><c:out value="${i.product.productName}"/></td><td>${i.quantity}</td>
        <td>RM <fmt:formatNumber value="${i.subtotal}" minFractionDigits="2" maxFractionDigits="2"/></td></tr>
    </c:forEach>
</table>
<p class="total"><strong>Total: RM <fmt:formatNumber value="${cartTotal}" minFractionDigits="2" maxFractionDigits="2"/></strong></p>

<div class="card">
<c:choose>
<c:when test="${empty addresses}">
    <p>You have no saved address yet. Add one to continue:</p>
    <form class="stack" method="post" action="${pageContext.request.contextPath}/addresses">
        <input type="hidden" name="next" value="checkout">
        <%@ include file="/WEB-INF/views/customer/address-fields.jspf" %>
        <p><button type="submit">Save address</button></p>
    </form>
</c:when>
<c:otherwise>
    <form class="stack" method="post" action="${pageContext.request.contextPath}/checkout">
        <label for="addressId">Delivery address</label>
        <select id="addressId" name="addressId" required>
            <c:forEach var="a" items="${addresses}">
                <option value="${a.addressId}"><c:out value="${a.fullAddress}"/></option>
            </c:forEach>
        </select>
        <label for="paymentMethod">Payment method</label>
        <select id="paymentMethod" name="paymentMethod" required>
            <option value="CASH">Cash on delivery</option>
            <option value="CARD">Card</option>
            <option value="ONLINE_BANKING">Online banking</option>
            <option value="EWALLET">E-wallet</option>
        </select>
        <p><button type="submit">Place order</button>
           <a class="btn secondary" href="${pageContext.request.contextPath}/addresses">Manage addresses</a></p>
    </form>
</c:otherwise>
</c:choose>
</div>
<%@ include file="/WEB-INF/views/fragments/footer.jspf" %>
