<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="java.util.List, com.swiggyclone.model.Restaurant" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Restaurants near you - SwiggyClone</title>
    <link rel="stylesheet" href="css/style.css">
</head>
<body>

<%@ include file="navbar.jsp" %>

<div class="container">
    <form class="search-bar" action="home" method="get" style="margin-bottom:34px;">
        <input type="text" name="q" placeholder="Search for restaurants or cuisines..."
               value="<%=request.getAttribute("keyword") != null ? request.getAttribute("keyword") : ""%>" />
        <button type="submit">Search</button>
    </form>

    <% if (request.getAttribute("error") != null) { %>
        <div class="alert alert-error"><%=request.getAttribute("error")%></div>
    <% } %>

    <h2 class="section-title">Restaurants to explore</h2>

    <%
        List<Restaurant> restaurants = (List<Restaurant>) request.getAttribute("restaurants");
        if (restaurants == null || restaurants.isEmpty()) {
    %>
        <div class="empty-state">
            <h3>No restaurants found</h3>
            <p>Try a different search term.</p>
        </div>
    <%
        } else {
    %>
    <div class="grid">
        <% for (Restaurant r : restaurants) { %>
            <a href="restaurant?id=<%=r.getId()%>" class="rest-card">
                <img src="<%=r.getImageUrl()%>" alt="<%=r.getName()%>" onerror="this.src='https://via.placeholder.com/400x260?text=Restaurant'">
                <div class="info">
                    <h3><%=r.getName()%></h3>
                    <span class="cuisine"><%=r.getCuisine()%></span>
                    <div class="rest-meta">
                        <span class="rating-pill">★ <%=r.getRating()%></span>
                        <span><%=r.getDeliveryTime()%></span>
                    </div>
                </div>
            </a>
        <% } %>
    </div>
    <% } %>
</div>

</body>
</html>
