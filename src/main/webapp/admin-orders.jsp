<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="java.util.List, com.swiggyclone.model.Order" %>
<!DOCTYPE html>
<html lang="en">
<head>
<meta charset="UTF-8">
<title>Admin - Orders - SwiggyClone</title>
<link rel="stylesheet" href="<%=request.getContextPath()%>/css/style.css">
<meta http-equiv="refresh" content="20">
</head>
<body>
<%@ include file="navbar.jsp" %>
<div class="container" style="max-width:900px;">
    <h2 class="section-title">Incoming orders</h2>
    <% if (request.getAttribute("error") != null) { %>
        <div class="alert alert-error"><%=request.getAttribute("error")%></div>
    <% } %>
    <%
        List<Order> orders = (List<Order>) request.getAttribute("orders");
        if (orders == null || orders.isEmpty()) {
    %>
        <div class="empty-state"><h3>No active orders right now</h3></div>
    <%
        } else {
            for (Order o : orders) {
                String slug = o.getStatus().replace(" ", "-").toLowerCase();
    %>
        <div class="admin-order-card">
            <div class="admin-order-head">
                <div>
                    <b>Order #<%=o.getId()%></b> · <%=o.getCustomerName()%>
                    <div style="font-size:13px;color:#686B78;"><%=o.getDeliveryAddress()%></div>
                </div>
                <span class="status-badge status-<%=slug%>"><%=o.getStatus()%></span>
            </div>
            <div style="margin:10px 0;font-weight:700;">₹<%=(int)o.getTotalAmount()%></div>
            <div style="display:flex;gap:10px;align-items:center;flex-wrap:wrap;">
                <form action="<%=request.getContextPath()%>/admin/orders" method="post" style="display:flex;gap:10px;align-items:center;">
                    <input type="hidden" name="orderId" value="<%=o.getId()%>">
                    <% if ("Placed".equalsIgnoreCase(o.getStatus())) { %>
                        <input type="hidden" name="newStatus" value="Preparing">
                        <button type="submit" class="btn btn-primary">Accept &amp; start preparing</button>
                    <% } else if ("Preparing".equalsIgnoreCase(o.getStatus())) { %>
                        <input type="hidden" name="newStatus" value="Ready for Pickup">
                        <button type="submit" class="btn btn-primary">Mark ready for pickup</button>
                    <% } else { %>
                        <span style="color:#686B78;font-size:13.5px;margin-right:10px;">
                            <% if (o.getDeliveryAgent()!=null) { %>Assigned to <%=o.getDeliveryAgent()%><% } else { %>Waiting for pickup<% } %>
                        </span>
                        <input type="hidden" name="newStatus" value="Delivered">
                        <button type="submit" class="btn btn-primary" style="background:#2E7D32;">✓ Mark as Completed</button>
                    <% } %>
                </form>

                <form action="<%=request.getContextPath()%>/admin/orders" method="post"
                      onsubmit="return confirm('Delete order #<%=o.getId()%>? This cannot be undone.');">
                    <input type="hidden" name="orderId" value="<%=o.getId()%>">
                    <input type="hidden" name="action" value="delete">
                    <button type="submit" class="btn" style="border:1.5px solid #C1272D;color:#C1272D;background:#fff;">🗑 Delete</button>
                </form>
            </div>
        </div>
    <%
            }
        }
    %>
</div>
</body>
</html>