package com.swiggyclone.servlet;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import com.swiggyclone.dao.OrderDAO;
import com.swiggyclone.model.Order;
import com.swiggyclone.model.User;

@WebServlet("/admin/orders")
public class AdminOrderServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private final OrderDAO orderDAO = new OrderDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        User admin = requireAdmin(request, response);
        if (admin == null) return;

        try {
            List<Order> orders = orderDAO.getOrdersByRestaurant(admin.getRestaurantId());
            request.setAttribute("orders", orders);
            request.getRequestDispatcher("/admin-orders.jsp").forward(request, response);
        } catch (SQLException e) {
            e.printStackTrace();
            request.setAttribute("error", "Could not load orders.");
            request.getRequestDispatcher("/admin-orders.jsp").forward(request, response);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        User admin = requireAdmin(request, response);
        if (admin == null) return;

        try {
            int orderId = Integer.parseInt(request.getParameter("orderId"));
            String action = request.getParameter("action");

            if ("delete".equals(action)) {
                orderDAO.deleteOrder(orderId);
            } else {
                String newStatus = request.getParameter("newStatus");
                orderDAO.updateStatus(orderId, newStatus);
            }
        } catch (SQLException | NumberFormatException e) {
            e.printStackTrace();
        }
        response.sendRedirect(request.getContextPath() + "/admin/orders");
    }

    private User requireAdmin(HttpServletRequest request, HttpServletResponse response) throws IOException {
        HttpSession session = request.getSession(false);
        User user = session != null ? (User) session.getAttribute("user") : null;
        if (user == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return null;
        }
        if (!"admin".equals(user.getRole())) {
            response.sendRedirect(request.getContextPath() + "/home");
            return null;
        }
        return user;
    }
}