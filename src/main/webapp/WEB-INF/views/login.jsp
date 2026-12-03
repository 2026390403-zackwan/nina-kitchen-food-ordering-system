<%@ include file="/WEB-INF/views/fragments/header.jspf" %>
<div class="narrow card">
    <h1>Log in</h1>
    <form class="stack" method="post" action="${pageContext.request.contextPath}/login">
        <label for="email">Email</label>
        <input id="email" type="email" name="email" value="<c:out value='${email}'/>" required>
        <label for="password">Password</label>
        <input id="password" type="password" name="password" required>
        <p><button type="submit">Log in</button></p>
    </form>
    <p class="muted">New here? <a href="${pageContext.request.contextPath}/register">Create an account</a></p>
</div>
<%@ include file="/WEB-INF/views/fragments/footer.jspf" %>
