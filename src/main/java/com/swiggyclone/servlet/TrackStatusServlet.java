package com.swiggyclone.servlet;

import java.io.IOException;
import java.io.PrintWriter;
import java.sql.SQLException;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import com.swiggyclone.dao.OrderDAO;
import com.swiggyclone.model.Order;
import com.swiggyclone.model.User;

@WebServlet("/trackStatus")
public class TrackStatusServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private final OrderDAO orderDAO = new OrderDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        response.setContentType("application/json");
        PrintWriter out = response.getWriter();

        HttpSession session = request.getSession(false);
        User user = session != null ? (User) session.getAttribute("user") : null;
        if (user == null) {
            out.print("{\"error\":\"not_logged_in\"}");
            return;
        }

        try {
            int orderId = Integer.parseInt(request.getParameter("orderId"));
            orderDAO.autoProgressStatus(orderId);
            Order order = orderDAO.getOrderById(orderId, user.getId());
            if (order == null) {
                out.print("{\"error\":\"not_found\"}");
                return;
            }

            long etaSeconds = computeEtaSeconds(order);
            String agent = order.getDeliveryAgent() == null ? "" : order.getDeliveryAgent().replace("\"", "'");

            out.print("{\"status\":\"" + order.getStatus() + "\","
                    + "\"deliveryAgent\":\"" + agent + "\","
                    + "\"etaSeconds\":" + etaSeconds + ","
                    + "\"estimatedMinutes\":" + order.getEstimatedMinutes() + "}");

        } catch (SQLException | NumberFormatException e) {
            out.print("{\"error\":\"server_error\"}");
        }
    }

    private long computeEtaSeconds(Order order) {
        long now = System.currentTimeMillis();
        if ("Delivered".equals(order.getStatus())) return 0;
        if ("Out for Delivery".equals(order.getStatus()) && order.getOutForDeliveryAt() != null) {
            long elapsed = (now - order.getOutForDeliveryAt().getTime()) / 1000;
            long total = (long) order.getEstimatedMinutes() * 60;
            return Math.max(total - elapsed, 0);
        }
        return (long) order.getEstimatedMinutes() * 60 + 300;
    }
}