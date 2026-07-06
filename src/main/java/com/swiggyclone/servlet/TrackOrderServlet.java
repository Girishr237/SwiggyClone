package com.swiggyclone.servlet;

import java.io.IOException;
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

@WebServlet("/track")
public class TrackOrderServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private final OrderDAO orderDAO = new OrderDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        User user = session != null ? (User) session.getAttribute("user") : null;
        if (user == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        try {
            int orderId = Integer.parseInt(request.getParameter("orderId"));
            orderDAO.autoProgressStatus(orderId);
            Order order = orderDAO.getOrderById(orderId, user.getId());
            if (order == null) {
                response.sendRedirect(request.getContextPath() + "/order");
                return;
            }
            request.setAttribute("order", order);
            request.getRequestDispatcher("track.jsp").forward(request, response);
        } catch (SQLException | NumberFormatException e) {
            e.printStackTrace();
            response.sendRedirect(request.getContextPath() + "/order");
        }
    }
}