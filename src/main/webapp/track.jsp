<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="com.swiggyclone.model.Order" %>
<!DOCTYPE html>
<html lang="en">
<head>
<meta charset="UTF-8">
<title>Track order - SwiggyClone</title>
<link rel="stylesheet" href="css/style.css">
</head>
<body>
<%@ include file="navbar.jsp" %>
<%
    Order order = (Order) request.getAttribute("order");
%>
<div class="track-card">
    <h2 style="text-align:center;margin-bottom:4px;">Order #<%=order.getId()%></h2>
    <p style="text-align:center;color:#686B78;margin-bottom:20px;">From <%=order.getRestaurantName()%></p>

    <div class="track-eta">
        Estimated arrival
        <b id="etaDisplay">calculating...</b>
    </div>

    <div class="track-steps">
        <div class="fill" id="stepFill" style="width:0%;"></div>
        <div class="track-step" data-step="Placed"><div class="dot">1</div><span>Placed</span></div>
        <div class="track-step" data-step="Preparing"><div class="dot">2</div><span>Preparing</span></div>
        <div class="track-step" data-step="Ready for Pickup"><div class="dot">3</div><span>Ready</span></div>
        <div class="track-step" data-step="Out for Delivery"><div class="dot">4</div><span>On the way</span></div>
        <div class="track-step" data-step="Delivered"><div class="dot">5</div><span>Delivered</span></div>
    </div>

    <div class="rider-box" id="riderBox">Loading status...</div>
</div>

<script>
    var orderId = <%=order.getId()%>;
    var steps = ["Placed", "Preparing", "Ready for Pickup", "Out for Delivery", "Delivered"];

    function updateUI(status, etaSeconds, agent) {
        var idx = steps.indexOf(status);
        document.querySelectorAll('.track-step').forEach(function (el, i) {
            el.classList.toggle('done', i <= idx);
        });
        document.getElementById('stepFill').style.width = (idx / (steps.length - 1) * 100) + '%';

        var riderBox = document.getElementById('riderBox');
        if (status === 'Placed') riderBox.innerText = 'Waiting for the restaurant to accept your order...';
        else if (status === 'Preparing') riderBox.innerText = 'The restaurant is preparing your food.';
        else if (status === 'Ready for Pickup') riderBox.innerText = 'Ready — waiting for a delivery agent to pick it up.';
        else if (status === 'Out for Delivery') riderBox.innerText = (agent || 'Your delivery agent') + ' is on the way with your order.';
        else if (status === 'Delivered') riderBox.innerText = 'Delivered! Enjoy your meal.';

        var etaDisplay = document.getElementById('etaDisplay');
        if (status === 'Delivered') {
            etaDisplay.innerText = 'Delivered';
        } else {
            var mins = Math.floor(etaSeconds / 60);
            var secs = etaSeconds % 60;
            etaDisplay.innerText = mins + ' min ' + secs + ' sec';
        }
    }

    function poll() {
        fetch('trackStatus?orderId=' + orderId)
            .then(function (res) { return res.json(); })
            .then(function (data) {
                if (data.error) return;
                updateUI(data.status, data.etaSeconds, data.deliveryAgent);
                if (data.status !== 'Delivered') {
                    setTimeout(poll, 5000);
                }
            })
            .catch(function () { setTimeout(poll, 8000); });
    }

    poll();
</script>
</body>
</html>