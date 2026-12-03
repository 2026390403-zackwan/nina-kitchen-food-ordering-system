<%@ include file="/WEB-INF/views/fragments/header.jspf" %>
<h1>${product.productId > 0 ? 'Edit product' : 'New product'}</h1>
<div class="card narrow">
<form class="stack" method="post" action="${pageContext.request.contextPath}/admin/products">
    <input type="hidden" name="action" value="save">
    <input type="hidden" name="productId" value="${empty product ? 0 : product.productId}">
    <label>Name</label>
    <input name="productName" value="<c:out value='${product.productName}'/>" required>
    <label>Description</label>
    <textarea name="productDescription" rows="3"><c:out value="${product.productDescription}"/></textarea>
    <label>Category</label>
    <select name="categoryId" required>
        <c:forEach var="c" items="${categories}">
            <option value="${c.categoryId}" ${product.categoryId == c.categoryId ? 'selected' : ''}>
                <c:out value="${c.categoryName}"/></option>
        </c:forEach>
    </select>
    <label>Unit price (RM)</label>
    <input name="currentUnitPrice" type="number" step="0.01" min="0" value="${product.currentUnitPrice}" required>
    <label>Stock quantity</label>
    <input name="stockQuantity" type="number" min="0" value="${empty product ? 0 : product.stockQuantity}" required>
    <label>Availability</label>
    <select name="availabilityStatus">
        <option value="AVAILABLE" ${product.availabilityStatus == 'AVAILABLE' ? 'selected' : ''}>Available</option>
        <option value="UNAVAILABLE" ${product.availabilityStatus == 'UNAVAILABLE' ? 'selected' : ''}>Unavailable</option>
    </select>
    <p><button type="submit">Save</button>
       <a class="btn secondary" href="${pageContext.request.contextPath}/admin/products">Cancel</a></p>
</form>
</div>
<%@ include file="/WEB-INF/views/fragments/footer.jspf" %>
