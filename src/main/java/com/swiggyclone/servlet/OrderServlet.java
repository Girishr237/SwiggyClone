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

import com.swiggyclone.dao.CartDAO;
import com.swiggyclone.dao.OrderDAO;
import com.swiggyclone.model.CartItem;
import com.swiggyclone.model.Order;
import com.swiggyclone.model.User;

@WebServlet("/order")
public class OrderServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private final CartDAO cartDAO = new CartDAO();
    private final OrderDAO orderDAO = new OrderDAO();

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        User user = getLoggedInUser(request);
        if (user == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        String action = request.getParameter("action");

        if ("clearAll".equals(action)) {
            try {
                orderDAO.deleteAllOrdersByUser(user.getId());
            } catch (SQLException e) {
                e.printStackTrace();
            }
            response.sendRedirect(request.getContextPath() + "/order");
            return;
        }

        String deliveryAddress = request.getParameter("deliveryAddress");
        String paymentMethod = request.getParameter("paymentMethod");
        String cardNumber = request.getParameter("cardNumber");
        String upiId = request.getParameter("upiId");

        try {
            List<CartItem> items = cartDAO.getCartItems(user.getId());
            if (items.isEmpty()) {
                response.sendRedirect(request.getContextPath() + "/cart");
                return;
            }

            double total = 0;
            for (CartItem item : items) {
                total += item.getSubtotal();
            }

            int restaurantId = items.get(0).getRestaurantId();
            int orderId = orderDAO.placeOrder(user.getId(), restaurantId, items, deliveryAddress);

            // Build a masked payment reference for the bill (last 4 digits only)
            String paymentRef = "";
            if ("Card".equals(paymentMethod) && cardNumber != null) {
                String digits = cardNumber.replaceAll("\\D", "");
                if (digits.length() >= 4) {
                    paymentRef = "Card ending " + digits.substring(digits.length() - 4);
                }
            } else if ("UPI".equals(paymentMethod) && upiId != null && !upiId.isBlank()) {
                paymentRef = "UPI: " + upiId;
            } else if ("Cash on Delivery".equals(paymentMethod)) {
                paymentRef = "Cash on Delivery";
            }

            cartDAO.clearCart(user.getId());

            request.setAttribute("orderId", orderId);
            request.setAttribute("cartItems", items);
            request.setAttribute("total", total);
            request.setAttribute("deliveryAddress", deliveryAddress);
            request.setAttribute("paymentMethod", paymentMethod);
            request.setAttribute("paymentRef", paymentRef);
            request.getRequestDispatcher("order-success.jsp").forward(request, response);

        } catch (SQLException e) {
            e.printStackTrace();
            request.setAttribute("error", "Could not place your order. Please try again.");
            request.getRequestDispatcher("cart.jsp").forward(request, response);
        }
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        User user = getLoggedInUser(request);
        if (user == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        try {
            List<Order> orders = orderDAO.getOrdersByUser(user.getId());
            request.setAttribute("orders", orders);
            request.getRequestDispatcher("orders.jsp").forward(request, response);
        } catch (SQLException e) {
            e.printStackTrace();
            request.setAttribute("error", "Could not load your orders.");
            request.getRequestDispatcher("orders.jsp").forward(request, response);
        }
    }

    private User getLoggedInUser(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        return session != null ? (User) session.getAttribute("user") : null;
    }
}