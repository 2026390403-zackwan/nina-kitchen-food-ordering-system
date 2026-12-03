<%@ include file="/WEB-INF/views/fragments/header.jspf" %>
<h1>Menu</h1>
<div class="filters">
    <a href="${pageContext.request.contextPath}/menu" class="${selectedCategory == 0 ? 'active' : ''}">All</a>
    <c:forEach var="cat" items="${categories}">
        <a href="${pageContext.request.contextPath}/menu?category=${cat.categoryId}"
           class="${selectedCategory == cat.categoryId ? 'active' : ''}"><c:out value="${cat.categoryName}"/></a>
    </c:forEach>
</div>
<c:if test="${empty products}"><p class="muted">No items available right now.</p></c:if>
<div class="grid">
<c:forEach var="p" items="${products}">
    <div class="card">
        <h3><c:out value="${p.productName}"/></h3>
        <div class="muted"><c:out value="${p.categoryName}"/></div>
        <p><c:out value="${p.productDescription}"/></p>
        <p class="price">RM <fmt:formatNumber value="${p.currentUnitPrice}" minFractionDigits="2" maxFractionDigits="2"/></p>
        <c:choose>
            <c:when test="${empty sessionScope.user}">
                <a class="btn" href="${pageContext.request.contextPath}/login">Log in to order</a>
            </c:when>
            <c:when test="${not sessionScope.user.admin}">
                <form class="inline" method="post" action="${pageContext.request.contextPath}/cart">
                    <input type="hidden" name="action" value="add">
                    <input type="hidden" name="productId" value="${p.productId}">
                    <input type="number" name="quantity" value="1" min="1" max="${p.stockQuantity}">
                    <button type="submit">Add to cart</button>
                </form>
            </c:when>
        </c:choose>
    </div>
</c:forEach>
</div>
<%@ include file="/WEB-INF/views/fragments/footer.jspf" %>
