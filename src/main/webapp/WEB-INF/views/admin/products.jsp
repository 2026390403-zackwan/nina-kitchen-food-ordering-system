<%@ include file="/WEB-INF/views/fragments/header.jspf" %>
<h1>Manage products</h1>
<p><a class="btn" href="${pageContext.request.contextPath}/admin/products?action=new">+ New product</a></p>
<table>
    <tr><th>Name</th><th>Category</th><th>Price</th><th>Stock</th><th>Status</th><th></th></tr>
    <c:forEach var="p" items="${products}">
    <tr>
        <td><c:out value="${p.productName}"/></td>
        <td><c:out value="${p.categoryName}"/></td>
        <td>RM <fmt:formatNumber value="${p.currentUnitPrice}" minFractionDigits="2" maxFractionDigits="2"/></td>
        <td>${p.stockQuantity}</td>
        <td><span class="badge">${p.availabilityStatus}</span></td>
        <td>
            <a href="${pageContext.request.contextPath}/admin/products?action=edit&id=${p.productId}">Edit</a>
            <form method="post" action="${pageContext.request.contextPath}/admin/products"
                  onsubmit="return confirm('Delete this product?')">
                <input type="hidden" name="action" value="delete">
                <input type="hidden" name="productId" value="${p.productId}">
                <button class="danger" type="submit">Delete</button>
            </form>
        </td>
    </tr>
    </c:forEach>
</table>
<%@ include file="/WEB-INF/views/fragments/footer.jspf" %>
