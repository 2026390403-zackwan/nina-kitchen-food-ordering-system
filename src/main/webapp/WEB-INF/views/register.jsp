<%@ include file="/WEB-INF/views/fragments/header.jspf" %>
<div class="narrow card">
    <h1>Create account</h1>
    <form class="stack" method="post" action="${pageContext.request.contextPath}/register">
        <label for="name">Full name</label>
        <input id="name" name="name" value="<c:out value='${name}'/>" required>
        <label for="email">Email</label>
        <input id="email" type="email" name="email" value="<c:out value='${email}'/>" required>
        <label for="phone">Phone</label>
        <input id="phone" name="phone" value="<c:out value='${phone}'/>">
        <label for="password">Password (min 8 characters)</label>
        <input id="password" type="password" name="password" minlength="8" required>
        <p><button type="submit">Register</button></p>
    </form>
</div>
<%@ include file="/WEB-INF/views/fragments/footer.jspf" %>
