<%@ page isErrorPage="true" %>
<%@ include file="/WEB-INF/views/fragments/header.jspf" %>
<div class="card">
    <h1>Something went wrong</h1>
    <p>The page you requested could not be shown (access denied, not found, or an unexpected error).</p>
    <p><a href="${pageContext.request.contextPath}/menu">Back to the menu</a></p>
</div>
<%@ include file="/WEB-INF/views/fragments/footer.jspf" %>
