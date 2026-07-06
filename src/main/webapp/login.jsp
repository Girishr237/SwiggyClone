<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Log in - SwiggyClone</title>
    <link rel="stylesheet" href="css/style.css">
</head>
<body>

<%@ include file="navbar.jsp" %>

<div class="form-card">
    <h2>Welcome back</h2>
    <p class="sub">Log in to continue ordering.</p>

    <% if (request.getAttribute("error") != null) { %>
        <div class="alert alert-error"><%=request.getAttribute("error")%></div>
    <% } %>
    <% if (request.getAttribute("success") != null) { %>
        <div class="alert alert-success"><%=request.getAttribute("success")%></div>
    <% } %>

    <form action="login" method="post">
        <div class="field">
            <label>Email</label>
            <input type="email" name="email" required>
        </div>
        <div class="field">
            <label>Password</label>
            <input type="password" name="password" required>
        </div>
        <button type="submit" class="btn btn-primary btn-block">Log in</button>
    </form>

    <div class="form-footer">
        New here? <a href="register">Create an account</a>
    </div>
</div>

<script src="js/script.js"></script>
</body>
</html>
