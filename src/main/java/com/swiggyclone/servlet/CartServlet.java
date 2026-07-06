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
import com.swiggyclone.dao.MenuDAO;
import com.swiggyclone.model.CartItem;
import com.swiggyclone.model.MenuItem;
import com.swiggyclone.model.User;

@WebServlet("/cart")
public class CartServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private final CartDAO cartDAO = new CartDAO();
    private final MenuDAO menuDAO = new MenuDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        User user = getLoggedInUser(request);
        if (user == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        String action = request.getParameter("action");
        try {
            if ("add".equals(action)) {
                int menuItemId = Integer.parseInt(request.getParameter("menuItemId"));
                MenuItem item = menuDAO.getMenuItemById(menuItemId);
                if (item != null) {
                    int cartRestaurantId = cartDAO.getCartRestaurantId(user.getId());
                    if (cartRestaurantId != -1 && cartRestaurantId != item.getRestaurantId()) {
                        cartDAO.clearCart(user.getId());
                    }
                    cartDAO.addItem(user.getId(), menuItemId);
                }
                String back = request.getParameter("back");
                response.sendRedirect(back != null ? back : request.getContextPath() + "/cart");
                return;
            } else if ("update".equals(action)) {
                int cartId = Integer.parseInt(request.getParameter("cartId"));
                int quantity = Integer.parseInt(request.getParameter("quantity"));
                cartDAO.updateQuantity(cartId, quantity);
            } else if ("remove".equals(action)) {
                int cartId = Integer.parseInt(request.getParameter("cartId"));
                cartDAO.removeItem(cartId);
            }

            List<CartItem> items = cartDAO.getCartItems(user.getId());
            double total = 0;
            for (CartItem item : items) {
                total += item.getSubtotal();
            }
            request.setAttribute("cartItems", items);
            request.setAttribute("total", total);
            request.getRequestDispatcher("cart.jsp").forward(request, response);

        } catch (SQLException | NumberFormatException e) {
            e.printStackTrace();
            request.setAttribute("error", "Something went wrong with your cart.");
            request.getRequestDispatcher("cart.jsp").forward(request, response);
        }
    }

    private User getLoggedInUser(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        return session != null ? (User) session.getAttribute("user") : null;
    }
}