package com.swiggyclone.servlet;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import com.swiggyclone.dao.RestaurantDAO;
import com.swiggyclone.model.Restaurant;

@WebServlet("/home")
public class HomeServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private final RestaurantDAO restaurantDAO = new RestaurantDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String keyword = request.getParameter("q");
        try {
            List<Restaurant> restaurants = restaurantDAO.searchRestaurants(keyword);
            request.setAttribute("restaurants", restaurants);
            request.setAttribute("keyword", keyword == null ? "" : keyword);
            request.getRequestDispatcher("home.jsp").forward(request, response);
        } catch (SQLException e) {
            e.printStackTrace();
            request.setAttribute("error", "Could not load restaurants. Check the database connection.");
            request.getRequestDispatcher("home.jsp").forward(request, response);
        }
    }
}