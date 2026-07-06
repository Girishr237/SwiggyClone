<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="java.util.List, com.swiggyclone.model.CartItem" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Your Cart - SwiggyClone</title>
    <link rel="stylesheet" href="css/style.css">
</head>
<body>

<%@ include file="navbar.jsp" %>

<div class="container" style="max-width:760px;">
    <h2 class="section-title">Your cart</h2>

    <% if (request.getAttribute("error") != null) { %>
        <div class="alert alert-error"><%=request.getAttribute("error")%></div>
    <% } %>

    <%
        List<CartItem> cartItems = (List<CartItem>) request.getAttribute("cartItems");
        Double total = (Double) request.getAttribute("total");
        if (cartItems == null || cartItems.isEmpty()) {
    %>
        <div class="empty-state">
            <h3>Your cart is empty</h3>
            <p>Looks like you haven't added anything yet.</p>
            <a href="home" class="btn btn-primary" style="margin-top:14px;display:inline-block;">Browse restaurants</a>
        </div>
    <%
        } else {
    %>
        <p style="color:#686B78;margin-bottom:16px;">From <b><%=cartItems.get(0).getRestaurantName()%></b></p>

        <% for (CartItem item : cartItems) { %>
            <div class="cart-item">
                <div>
                    <h4 style="margin-bottom:4px;"><%=item.getName()%></h4>
                    <span style="color:#686B78;font-size:13.5px;">₹<%=(int)item.getPrice()%> each</span>
                </div>
                <div style="display:flex;align-items:center;gap:20px;">
                    <form action="cart" method="get" style="display:flex;align-items:center;gap:10px;">
                        <input type="hidden" name="action" value="update">
                        <input type="hidden" name="cartId" value="<%=item.getCartId()%>">
                        <div class="qty-control">
                            <button type="submit" name="quantity" value="<%=item.getQuantity()-1%>">−</button>
                            <span><%=item.getQuantity()%></span>
                            <button type="submit" name="quantity" value="<%=item.getQuantity()+1%>">+</button>
                        </div>
                    </form>
                    <span style="font-weight:700;min-width:60px;text-align:right;">₹<%=(int)item.getSubtotal()%></span>
                    <a class="remove-link" style="color:#C1272D;font-size:13px;font-weight:600;"
                       href="cart?action=remove&cartId=<%=item.getCartId()%>">Remove</a>
                </div>
            </div>
        <% } %>

        <div class="cart-summary">
            <div class="summary-row"><span>Item total</span><span>₹<%=(int)(double)total%></span></div>
            <div class="summary-row"><span>Delivery fee</span><span>₹30</span></div>
            <div class="summary-row total"><span>To pay</span><span>₹<%=(int)(double)total + 30%></span></div>
        </div>

        <form id="checkoutForm" action="order" method="post" class="form-card" style="margin:24px 0 0;max-width:100%;" onsubmit="return validatePayment();">
            <h3 style="margin-bottom:14px;">Delivery details</h3>
            <div class="field">
                <label>Delivery address</label>
                <textarea id="deliveryAddress" name="deliveryAddress" rows="3" required placeholder="Enter your full delivery address"></textarea>
            </div>

            <h3 style="margin:22px 0 14px;">Payment method</h3>

            <div class="pay-tabs">
                <div class="pay-tab active" data-target="pay-card" onclick="selectPayTab(this,'pay-card')">💳 Card</div>
                <div class="pay-tab" data-target="pay-upi" onclick="selectPayTab(this,'pay-upi')">📱 UPI</div>
                <div class="pay-tab" data-target="pay-cod" onclick="selectPayTab(this,'pay-cod')">💵 Cash on Delivery</div>
            </div>

            <input type="hidden" name="paymentMethod" id="paymentMethod" value="Card">

            <!-- CARD PANEL -->
            <div id="pay-card" class="pay-panel">
                <div class="field">
                    <label>Card number</label>
                    <input type="text" id="cardNumber" name="cardNumber" maxlength="19" placeholder="1234 5678 9012 3456" oninput="formatCardNumber(this)">
                </div>
                <div style="display:flex;gap:14px;">
                    <div class="field" style="flex:1;">
                        <label>Expiry (MM/YY)</label>
                        <input type="text" id="cardExpiry" name="cardExpiry" maxlength="5" placeholder="MM/YY" oninput="formatExpiry(this)">
                    </div>
                    <div class="field" style="flex:1;">
                        <label>CVV</label>
                        <input type="password" id="cardCvv" name="cardCvv" maxlength="3" placeholder="123">
                    </div>
                </div>
                <div class="field">
                    <label>Name on card</label>
                    <input type="text" id="cardName" name="cardName" placeholder="As printed on card">
                </div>
            </div>

            <!-- UPI PANEL -->
            <div id="pay-upi" class="pay-panel" style="display:none;">
                <div class="upi-box">
                    <img id="upiQr" src="" alt="UPI QR code" width="180" height="180">
                    <p style="margin:10px 0 4px;font-size:13.5px;color:#686B78;">Scan with any UPI app, or enter your UPI ID below</p>
                    <input type="text" id="upiId" name="upiId" placeholder="yourname@upi" style="max-width:260px;margin:8px auto 12px;">
                    <br>
                    <label style="font-size:13.5px;">
                        <input type="checkbox" id="upiConfirm" onchange="toggleUpiConfirm()"> I've completed the payment in my UPI app
                    </label>
                </div>
            </div>

            <!-- COD PANEL -->
            <div id="pay-cod" class="pay-panel" style="display:none;">
                <p style="color:#686B78;font-size:14px;">Pay in cash when your order arrives.</p>
            </div>

            <button type="submit" id="placeOrderBtn" class="btn btn-primary btn-block" style="margin-top:20px;">Place order · ₹<%=(int)(double)total + 30%></button>
        </form>
    <% } %>
</div>

<script src="js/script.js"></script>
</body>
</html>