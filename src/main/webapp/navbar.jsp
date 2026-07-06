<%@ page import="com.swiggyclone.model.User" %>
<%
    User navUser = (session != null) ? (User) session.getAttribute("user") : null;
%>
<div class="navbar">
    <a href="<%=request.getContextPath()%>/home" class="logo">Swiggy<span>Clone</span></a>
    <div class="nav-links">
        <a href="<%=request.getContextPath()%>/home">Restaurants</a>
        <% if (navUser != null) { %>
            <% if ("admin".equals(navUser.getRole())) { %>
                <a href="<%=request.getContextPath()%>/admin/orders">Admin</a>
            <% } %>
            <a href="<%=request.getContextPath()%>/order">My Orders</a>
            <a href="<%=request.getContextPath()%>/cart">Cart 🛒</a>
            <span style="color:#686B78;">Hi, <%=navUser.getName()%></span>
            <a href="<%=request.getContextPath()%>/logout" class="btn btn-outline">Logout</a>
        <% } else { %>
            <a href="<%=request.getContextPath()%>/login" class="btn btn-outline">Login</a>
            <a href="<%=request.getContextPath()%>/register" class="btn btn-primary">Sign up</a>
        <% } %>
    </div>
</div>