<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>SwiggyClone - Food delivery, simplified</title>
    <link rel="stylesheet" href="css/style.css">
</head>
<body>

<%@ include file="navbar.jsp" %>

<div class="hero">
    <h1>Craving something? <span class="accent">We'll bring it.</span></h1>
    <p>Order from the best restaurants near you, track it live, and dig in.</p>
    <form class="search-bar" action="home" method="get">
        <input type="text" name="q" placeholder="Search for restaurants or cuisines..." />
        <button type="submit">Search</button>
    </form>
</div>

<div class="container">
    <h2 class="section-title">Popular cuisines</h2>
    <div class="grid">
        <a href="home?q=North Indian" class="rest-card"><div class="info"><h3>North Indian</h3><span class="cuisine">Curries, tandoor & more</span></div></a>
        <a href="home?q=Pizza" class="rest-card"><div class="info"><h3>Pizza</h3><span class="cuisine">Cheesy Italian favorites</span></div></a>
        <a href="home?q=Chinese" class="rest-card"><div class="info"><h3>Chinese</h3><span class="cuisine">Noodles, rice & starters</span></div></a>
        <a href="home?q=Desserts" class="rest-card"><div class="info"><h3>Desserts</h3><span class="cuisine">Sweet endings</span></div></a>
    </div>
</div>

</body>
</html>
