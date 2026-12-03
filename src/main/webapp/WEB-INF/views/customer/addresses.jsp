<%@ include file="/WEB-INF/views/fragments/header.jspf" %>
<h1>My addresses</h1>
<c:if test="${not empty addresses}">
<table>
    <tr><th>Address</th><th></th></tr>
    <c:forEach var="a" items="${addresses}">
    <tr><td><c:out value="${a.fullAddress}"/></td>
        <td><form method="post" action="${pageContext.request.contextPath}/addresses">
            <input type="hidden" name="action" value="delete">
            <input type="hidden" name="addressId" value="${a.addressId}">
            <button class="danger" type="submit">Delete</button></form></td></tr>
    </c:forEach>
</table>
</c:if>
<div class="card" style="margin-top:16px">
    <h3>Add an address</h3>
    <form class="stack" method="post" action="${pageContext.request.contextPath}/addresses">
        <%@ include file="/WEB-INF/views/customer/address-fields.jspf" %>
        <p><button type="submit">Save address</button></p>
    </form>
</div>
<%@ include file="/WEB-INF/views/fragments/footer.jspf" %>
