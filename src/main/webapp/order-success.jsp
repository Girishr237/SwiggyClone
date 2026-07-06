<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="java.util.List, com.swiggyclone.model.CartItem" %>
<%@ page import="java.text.SimpleDateFormat, java.util.Date" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <title>Order Confirmed - SwiggyClone</title>
    <link rel="stylesheet" href="css/style.css">
</head>
<body>

<%@ include file="navbar.jsp" %>

<%
    List<CartItem> billItems = (List<CartItem>) request.getAttribute("cartItems");
    Double total = (Double) request.getAttribute("total");
    Object orderIdObj = request.getAttribute("orderId");
    String address = (String) request.getAttribute("deliveryAddress");
    String paymentMethod = (String) request.getAttribute("paymentMethod");
    String paymentRef = (String) request.getAttribute("paymentRef");
    String dateStr = new SimpleDateFormat("dd MMM yyyy, hh:mm a").format(new Date());
    double deliveryFee = 30;
%>

<div class="bill-card">
    <div style="text-align:center;font-size:40px;">✅</div>
    <h2>Order placed!</h2>
    <p class="bill-sub">Order #<%=orderIdObj%> · <%=dateStr%></p>

    <div class="bill-meta">
        <div><b>Deliver to:</b> <%=address%></div>
        <div><b>Payment:</b> <%=paymentMethod%><% if (paymentRef != null && !paymentRef.isEmpty()) { %> (<%=paymentRef%>)<% } %></div>
    </div>

    <h3 style="margin:16px 0 8px;font-size:15px;">Bill details</h3>
    <% if (billItems != null) {
        for (CartItem item : billItems) { %>
            <div class="bill-row">
                <span><%=item.getName()%> x <%=item.getQuantity()%></span>
                <span>₹<%=(int)item.getSubtotal()%></span>
            </div>
    <%  }
    } %>
    <div class="bill-row">
        <span>Delivery fee</span>
        <span>₹<%=(int)deliveryFee%></span>
    </div>
    <div class="bill-row total">
        <span>Total paid</span>
        <span>₹<%=total != null ? (int)(double)total + (int)deliveryFee : 0%></span>
    </div>

    <div style="display:flex;gap:12px;margin-top:22px;" class="no-print">
        <button onclick="window.print()" class="btn btn-primary" style="flex:1;">🖨 Print bill</button>
        <a href="order" class="btn" style="flex:1;text-align:center;border:1.5px solid #ddd;">View my orders</a>
    </div>
</div>

</body>
</html>