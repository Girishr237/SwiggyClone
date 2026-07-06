package com.swiggyclone.servlet;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import com.swiggyclone.dao.MenuDAO;
import com.swiggyclone.dao.RestaurantDAO;
import com.swiggyclone.model.MenuItem;
import com.swiggyclone.model.Restaurant;

@WebServlet("/restaurant")
public class RestaurantServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private final RestaurantDAO restaurantDAO = new RestaurantDAO();
    private final MenuDAO menuDAO = new MenuDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        try {
            int id = Integer.parseInt(request.getParameter("id"));
            Restaurant restaurant = restaurantDAO.getRestaurantById(id);
            if (restaurant == null) {
                response.sendRedirect(request.getContextPath() + "/home");
                return;
            }
            List<MenuItem> menu = menuDAO.getMenuByRestaurant(id);
            request.setAttribute("restaurant", restaurant);
            request.setAttribute("menu", menu);
            request.getRequestDispatcher("restaurant.jsp").forward(request, response);
        } catch (NumberFormatException e) {
            response.sendRedirect(request.getContextPath() + "/home");
        } catch (SQLException e) {
            e.printStackTrace();
            request.setAttribute("error", "Could not load the menu. Check the database connection.");
            request.getRequestDispatcher("home.jsp").forward(request, response);
        }
    }
}