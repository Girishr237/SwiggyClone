<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="java.util.List, com.swiggyclone.model.Order" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>My Orders - SwiggyClone</title>
    <link rel="stylesheet" href="css/style.css">
</head>
<body>

<%@ include file="navbar.jsp" %>

<div class="container" style="max-width:760px;">
    <%
        List<Order> orders = (List<Order>) request.getAttribute("orders");
    %>
    <div style="display:flex;justify-content:space-between;align-items:center;">
        <h2 class="section-title">My orders</h2>
        <% if (orders != null && !orders.isEmpty()) { %>
            <form action="<%=request.getContextPath()%>/order" method="post"
                  onsubmit="return confirm('Clear all your orders? This cannot be undone.');">
                <input type="hidden" name="action" value="clearAll">
                <button type="submit" class="btn" style="border:1.5px solid #C1272D;color:#C1272D;background:#fff;">🗑 Clear all orders</button>
            </form>
        <% } %>
    </div>

    <% if (request.getAttribute("error") != null) { %>
        <div class="alert alert-error"><%=request.getAttribute("error")%></div>
    <% } %>

    <%
        if (orders == null || orders.isEmpty()) {
    %>
        <div class="empty-state">
            <h3>No orders yet</h3>
            <p>When you place an order, it'll show up here.</p>
            <a href="home" class="btn btn-primary" style="margin-top:14px;display:inline-block;">Browse restaurants</a>
        </div>
    <%
        } else {
            for (Order o : orders) {
    %>
        <div class="order-card">
            <div>
                <h4 style="margin-bottom:6px;"><%=o.getRestaurantName()%></h4>
                <span style="color:#686B78;font-size:13.5px;"><%=o.getOrderDate()%></span><br>
                <span style="color:#686B78;font-size:13px;">Deliver to: <%=o.getDeliveryAddress()%></span>
            </div>
            <div style="text-align:right;">
                <div class="status-pill"><%=o.getStatus()%></div>
                <div style="font-weight:700;margin-top:8px;">₹<%=(int)o.getTotalAmount()%></div>
                <% if (!"Delivered".equals(o.getStatus())) { %>
                    <a href="track?orderId=<%=o.getId()%>" class="btn btn-primary" style="margin-top:8px;display:inline-block;font-size:13px;padding:6px 14px;">Track order</a>
                <% } %>
            </div>
        </div>
    <%
            }
        }
    %>
</div>

</body>
</html>