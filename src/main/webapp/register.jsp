<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Sign up - SwiggyClone</title>
    <link rel="stylesheet" href="css/style.css">
</head>
<body>

<%@ include file="navbar.jsp" %>

<div class="form-card">
    <h2>Create your account</h2>
    <p class="sub">Sign up to start ordering.</p>

    <% if (request.getAttribute("error") != null) { %>
        <div class="alert alert-error"><%=request.getAttribute("error")%></div>
    <% } %>

    <form action="register" method="post">
        <div class="field">
            <label>Full name</label>
            <input type="text" name="name" required>
        </div>
        <div class="field">
            <label>Email</label>
            <input type="email" name="email" required>
        </div>
        <div class="field">
            <label>Password</label>
            <input type="password" name="password" required minlength="4">
        </div>
        <div class="field">
            <label>Phone</label>
            <input type="text" name="phone">
        </div>
        <div class="field">
            <label>Delivery address</label>
            <input type="text" name="address">
        </div>
        <button type="submit" class="btn btn-primary btn-block">Sign up</button>
    </form>

    <div class="form-footer">
        Already have an account? <a href="login">Log in</a>
    </div>
</div>

<script src="js/script.js"></script>
</body>
</html>
