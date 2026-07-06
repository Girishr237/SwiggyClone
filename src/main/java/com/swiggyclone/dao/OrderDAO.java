package com.swiggyclone.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import com.swiggyclone.model.CartItem;
import com.swiggyclone.model.Order;
import com.swiggyclone.util.DBConnection;

public class OrderDAO {

    private static final String[] AGENTS = { "Ravi Kumar", "Suresh M.", "Ahmed Khan", "Priya S.", "Vijay R." };

    public int placeOrder(int userId, int restaurantId, List<CartItem> items, String deliveryAddress) throws SQLException {
        double total = 0;
        for (CartItem item : items) {
            total += item.getSubtotal();
        }
        String orderSql = "INSERT INTO orders (user_id, restaurant_id, total_amount, delivery_address) VALUES (?, ?, ?, ?)";
        String itemSql = "INSERT INTO order_items (order_id, menu_item_id, quantity, price) VALUES (?, ?, ?, ?)";
        try (Connection con = DBConnection.getConnection()) {
            con.setAutoCommit(false);
            int orderId;
            try (PreparedStatement ps = con.prepareStatement(orderSql, Statement.RETURN_GENERATED_KEYS)) {
                ps.setInt(1, userId);
                ps.setInt(2, restaurantId);
                ps.setDouble(3, total);
                ps.setString(4, deliveryAddress);
                ps.executeUpdate();
                try (ResultSet keys = ps.getGeneratedKeys()) {
                    keys.next();
                    orderId = keys.getInt(1);
                }
            }
            try (PreparedStatement ps = con.prepareStatement(itemSql)) {
                for (CartItem item : items) {
                    ps.setInt(1, orderId);
                    ps.setInt(2, item.getMenuItemId());
                    ps.setInt(3, item.getQuantity());
                    ps.setDouble(4, item.getPrice());
                    ps.addBatch();
                }
                ps.executeBatch();
            }
            con.commit();
            return orderId;
        }
    }

    public List<Order> getOrdersByUser(int userId) throws SQLException {
        List<Order> list = new ArrayList<>();
        String sql = "SELECT o.*, r.name AS restaurant_name FROM orders o "
                + "JOIN restaurants r ON o.restaurant_id = r.id "
                + "WHERE o.user_id = ? ORDER BY o.order_date DESC";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapOrder(rs));
                }
            }
        }
        return list;
    }

    public Order getOrderById(int orderId, int userId) throws SQLException {
        String sql = "SELECT o.*, r.name AS restaurant_name FROM orders o "
                + "JOIN restaurants r ON o.restaurant_id = r.id "
                + "WHERE o.id = ? AND o.user_id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, orderId);
            ps.setInt(2, userId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapOrder(rs);
            }
        }
        return null;
    }

    public List<Order> getOrdersByRestaurant(Integer restaurantId) throws SQLException {
        List<Order> list = new ArrayList<>();
        String sql;
        boolean allRestaurants = (restaurantId == null);

        if (allRestaurants) {
            sql = "SELECT o.*, r.name AS restaurant_name, u.name AS customer_name "
                    + "FROM orders o "
                    + "JOIN restaurants r ON o.restaurant_id = r.id "
                    + "JOIN users u ON o.user_id = u.id "
                    + "WHERE o.status <> 'Delivered' "
                    + "ORDER BY o.order_date ASC";
        } else {
            sql = "SELECT o.*, r.name AS restaurant_name, u.name AS customer_name "
                    + "FROM orders o "
                    + "JOIN restaurants r ON o.restaurant_id = r.id "
                    + "JOIN users u ON o.user_id = u.id "
                    + "WHERE o.restaurant_id = ? AND o.status <> 'Delivered' "
                    + "ORDER BY o.order_date ASC";
        }

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            if (!allRestaurants) ps.setInt(1, restaurantId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Order o = mapOrder(rs);
                    o.setCustomerName(rs.getString("customer_name"));
                    list.add(o);
                }
            }
        }
        return list;
    }

    public List<Order> getCompletedOrdersByRestaurant(int restaurantId) throws SQLException {
        List<Order> list = new ArrayList<>();
        String sql = "SELECT o.*, r.name AS restaurant_name, u.name AS customer_name "
                + "FROM orders o "
                + "JOIN restaurants r ON o.restaurant_id = r.id "
                + "JOIN users u ON o.user_id = u.id "
                + "WHERE o.restaurant_id = ? AND o.status = 'Delivered' "
                + "ORDER BY o.order_date DESC";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, restaurantId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Order o = mapOrder(rs);
                    o.setCustomerName(rs.getString("customer_name"));
                    list.add(o);
                }
            }
        }
        return list;
    }

    public void deleteOrder(int orderId) throws SQLException {
        try (Connection con = DBConnection.getConnection()) {
            con.setAutoCommit(false);
            try (PreparedStatement ps1 = con.prepareStatement("DELETE FROM order_items WHERE order_id = ?")) {
                ps1.setInt(1, orderId);
                ps1.executeUpdate();
            }
            try (PreparedStatement ps2 = con.prepareStatement("DELETE FROM orders WHERE id = ?")) {
                ps2.setInt(1, orderId);
                ps2.executeUpdate();
            }
            con.commit();
        }
    }

    public void deleteAllOrdersByUser(int userId) throws SQLException {
        try (Connection con = DBConnection.getConnection()) {
            con.setAutoCommit(false);
            String itemSql = "DELETE oi FROM order_items oi "
                    + "JOIN orders o ON oi.order_id = o.id "
                    + "WHERE o.user_id = ?";
            try (PreparedStatement ps1 = con.prepareStatement(itemSql)) {
                ps1.setInt(1, userId);
                ps1.executeUpdate();
            }
            try (PreparedStatement ps2 = con.prepareStatement("DELETE FROM orders WHERE user_id = ?")) {
                ps2.setInt(1, userId);
                ps2.executeUpdate();
            }
            con.commit();
        }
    }

    public void updateStatus(int orderId, String newStatus) throws SQLException {
        String sql;
        if ("Ready for Pickup".equals(newStatus)) {
            String agent = AGENTS[new Random().nextInt(AGENTS.length)];
            sql = "UPDATE orders SET status = ?, ready_at = NOW(), delivery_agent = ? WHERE id = ?";
            try (Connection con = DBConnection.getConnection();
                 PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setString(1, newStatus);
                ps.setString(2, agent);
                ps.setInt(3, orderId);
                ps.executeUpdate();
            }
        } else {
            sql = "UPDATE orders SET status = ? WHERE id = ?";
            try (Connection con = DBConnection.getConnection();
                 PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setString(1, newStatus);
                ps.setInt(2, orderId);
                ps.executeUpdate();
            }
        }
    }

    /** Lazily simulates delivery progress based on elapsed time — called on each tracking poll. */
    public void autoProgressStatus(int orderId) throws SQLException {
        String selectSql = "SELECT status, ready_at, out_for_delivery_at, estimated_minutes FROM orders WHERE id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(selectSql)) {
            ps.setInt(1, orderId);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) return;
                String status = rs.getString("status");
                Timestamp readyAt = rs.getTimestamp("ready_at");
                Timestamp outAt = rs.getTimestamp("out_for_delivery_at");
                int estMinutes = rs.getInt("estimated_minutes");
                long now = System.currentTimeMillis();

                if ("Ready for Pickup".equals(status) && readyAt != null
                        && now - readyAt.getTime() > 90_000) {
                    try (PreparedStatement up = con.prepareStatement(
                            "UPDATE orders SET status='Out for Delivery', out_for_delivery_at=NOW() WHERE id=?")) {
                        up.setInt(1, orderId);
                        up.executeUpdate();
                    }
                } else if ("Out for Delivery".equals(status) && outAt != null
                        && now - outAt.getTime() > (long) estMinutes * 60_000) {
                    try (PreparedStatement up = con.prepareStatement(
                            "UPDATE orders SET status='Delivered', delivered_at=NOW() WHERE id=?")) {
                        up.setInt(1, orderId);
                        up.executeUpdate();
                    }
                }
            }
        }
    }

    private Order mapOrder(ResultSet rs) throws SQLException {
        Order o = new Order();
        o.setId(rs.getInt("id"));
        o.setUserId(rs.getInt("user_id"));
        o.setRestaurantId(rs.getInt("restaurant_id"));
        o.setRestaurantName(rs.getString("restaurant_name"));
        o.setTotalAmount(rs.getDouble("total_amount"));
        o.setStatus(rs.getString("status"));
        o.setDeliveryAddress(rs.getString("delivery_address"));
        o.setOrderDate(rs.getTimestamp("order_date"));
        o.setEstimatedMinutes(rs.getInt("estimated_minutes"));
        o.setReadyAt(rs.getTimestamp("ready_at"));
        o.setOutForDeliveryAt(rs.getTimestamp("out_for_delivery_at"));
        o.setDeliveredAt(rs.getTimestamp("delivered_at"));
        o.setDeliveryAgent(rs.getString("delivery_agent"));
        return o;
    }
}