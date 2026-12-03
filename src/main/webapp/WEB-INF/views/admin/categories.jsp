<%@ include file="/WEB-INF/views/fragments/header.jspf" %>
<h1>Categories</h1>
<table>
    <tr><th>Name</th><th></th></tr>
    <c:forEach var="c" items="${categories}">
    <tr>
        <td>
            <form class="inline" method="post" action="${pageContext.request.contextPath}/admin/categories">
                <input type="hidden" name="action" value="rename">
                <input type="hidden" name="categoryId" value="${c.categoryId}">
                <input name="categoryName" value="<c:out value='${c.categoryName}'/>" required>
                <button class="secondary" type="submit">Rename</button>
            </form>
        </td>
        <td>
            <form method="post" action="${pageContext.request.contextPath}/admin/categories"
                  onsubmit="return confirm('Delete this category?')">
                <input type="hidden" name="action" value="delete">
                <input type="hidden" name="categoryId" value="${c.categoryId}">
                <button class="danger" type="submit">Delete</button>
            </form>
        </td>
    </tr>
    </c:forEach>
</table>
<div class="card" style="margin-top:16px">
    <form class="inline" method="post" action="${pageContext.request.contextPath}/admin/categories">
        <input type="hidden" name="action" value="add">
        <input name="categoryName" placeholder="New category name" required>
        <button type="submit">Add category</button>
    </form>
</div>
<%@ include file="/WEB-INF/views/fragments/footer.jspf" %>
