package com.swiggyclone.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import com.swiggyclone.model.CartItem;
import com.swiggyclone.util.DBConnection;

public class CartDAO {

    // Returns the restaurant_id currently in the user's cart, or -1 if the cart is empty
    public int getCartRestaurantId(int userId) throws SQLException {
        String sql = "SELECT mi.restaurant_id FROM cart_items c "
                + "JOIN menu_items mi ON c.menu_item_id = mi.id "
                + "WHERE c.user_id = ? LIMIT 1";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : -1;
            }
        }
    }

    public void clearCart(int userId) throws SQLException {
        String sql = "DELETE FROM cart_items WHERE user_id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.executeUpdate();
        }
    }

    public void addItem(int userId, int menuItemId) throws SQLException {
        String checkSql = "SELECT id, quantity FROM cart_items WHERE user_id = ? AND menu_item_id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(checkSql)) {
            ps.setInt(1, userId);
            ps.setInt(2, menuItemId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    updateQuantity(rs.getInt("id"), rs.getInt("quantity") + 1);
                    return;
                }
            }
        }
        String insertSql = "INSERT INTO cart_items (user_id, menu_item_id, quantity) VALUES (?, ?, 1)";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(insertSql)) {
            ps.setInt(1, userId);
            ps.setInt(2, menuItemId);
            ps.executeUpdate();
        }
    }

    public void updateQuantity(int cartId, int quantity) throws SQLException {
        if (quantity <= 0) {
            removeItem(cartId);
            return;
        }
        String sql = "UPDATE cart_items SET quantity = ? WHERE id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, quantity);
            ps.setInt(2, cartId);
            ps.executeUpdate();
        }
    }

    public void removeItem(int cartId) throws SQLException {
        String sql = "DELETE FROM cart_items WHERE id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, cartId);
            ps.executeUpdate();
        }
    }

    public List<CartItem> getCartItems(int userId) throws SQLException {
        List<CartItem> list = new ArrayList<>();
        String sql = "SELECT c.id AS cart_id, c.quantity, mi.id AS menu_item_id, mi.name, mi.price, "
                + "mi.image_url, mi.restaurant_id, r.name AS restaurant_name "
                + "FROM cart_items c "
                + "JOIN menu_items mi ON c.menu_item_id = mi.id "
                + "JOIN restaurants r ON mi.restaurant_id = r.id "
                + "WHERE c.user_id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    CartItem item = new CartItem();
                    item.setCartId(rs.getInt("cart_id"));
                    item.setQuantity(rs.getInt("quantity"));
                    item.setMenuItemId(rs.getInt("menu_item_id"));
                    item.setName(rs.getString("name"));
                    item.setPrice(rs.getDouble("price"));
                    item.setImageUrl(rs.getString("image_url"));
                    item.setRestaurantId(rs.getInt("restaurant_id"));
                    item.setRestaurantName(rs.getString("restaurant_name"));
                    list.add(item);
                }
            }
        }
        return list;
    }

    public int getCartCount(int userId) throws SQLException {
        String sql = "SELECT COALESCE(SUM(quantity),0) AS total FROM cart_items WHERE user_id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt("total") : 0;
            }
        }
    }
}
