<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="java.util.List, java.util.LinkedHashMap, com.swiggyclone.model.Restaurant, com.swiggyclone.model.MenuItem" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <%
        Restaurant restaurant = (Restaurant) request.getAttribute("restaurant");
    %>
    <title><%=restaurant != null ? restaurant.getName() : "Restaurant"%> - SwiggyClone</title>
    <link rel="stylesheet" href="css/style.css">
</head>
<body>

<%@ include file="navbar.jsp" %>

<div class="container">
    <% if (restaurant != null) { %>
    <div class="rest-header">
        <img src="<%=restaurant.getImageUrl()%>" alt="<%=restaurant.getName()%>" onerror="this.src='https://via.placeholder.com/200x150?text=Restaurant'">
        <div>
            <h2><%=restaurant.getName()%></h2>
            <p style="color:#686B78;margin:6px 0;"><%=restaurant.getCuisine()%></p>
            <div class="rest-meta" style="gap:14px;">
                <span class="rating-pill">★ <%=restaurant.getRating()%></span>
                <span><%=restaurant.getDeliveryTime()%></span>
                <span><%=restaurant.getAddress()%></span>
            </div>
        </div>
    </div>

    <%
        List<MenuItem> menu = (List<MenuItem>) request.getAttribute("menu");
        LinkedHashMap<String, List<MenuItem>> byCategory = new LinkedHashMap<>();
        if (menu != null) {
            for (MenuItem m : menu) {
                byCategory.computeIfAbsent(m.getCategory(), k -> new java.util.ArrayList<>()).add(m);
            }
        }
        String currentUrl = "restaurant?id=" + restaurant.getId();
        for (String category : byCategory.keySet()) {
    %>
        <h3 class="menu-category"><%=category%></h3>
        <% for (MenuItem item : byCategory.get(category)) { %>
            <div class="menu-item">
                <div class="left">
                    <span class="veg-dot <%=item.isVeg() ? "" : "non-veg"%>"></span>
                    <h4 style="display:inline;"><%=item.getName()%></h4>
                    <p class="desc"><%=item.getDescription()%></p>
                    <span class="price">₹<%=(int)item.getPrice()%></span>
                </div>
                <div style="text-align:center;">
                    <img src="<%=item.getImageUrl()%>" alt="<%=item.getName()%>" onerror="this.src='https://via.placeholder.com/120x90?text=Food'"><br>
                    <a class="add-btn" style="display:inline-block;margin-top:8px;"
                       href="cart?action=add&menuItemId=<%=item.getId()%>&back=<%=java.net.URLEncoder.encode(currentUrl, "UTF-8")%>">ADD +</a>
                </div>
            </div>
        <% } %>
    <% } %>
    <% } else { %>
        <div class="empty-state"><h3>Restaurant not found</h3></div>
    <% } %>
</div>

</body>
</html>
