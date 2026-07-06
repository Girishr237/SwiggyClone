package com.swiggyclone.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import com.swiggyclone.model.Restaurant;
import com.swiggyclone.util.DBConnection;

public class RestaurantDAO {

    public List<Restaurant> getAllRestaurants() throws SQLException {
        return searchRestaurants(null);
    }

    // Pass null or "" to get all restaurants; otherwise filters by name/cuisine
    public List<Restaurant> searchRestaurants(String keyword) throws SQLException {
        List<Restaurant> list = new ArrayList<>();
        String sql = "SELECT * FROM restaurants";
        boolean hasKeyword = keyword != null && !keyword.trim().isEmpty();
        if (hasKeyword) {
            sql += " WHERE name LIKE ? OR cuisine LIKE ?";
        }
        sql += " ORDER BY rating DESC";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            if (hasKeyword) {
                String like = "%" + keyword.trim() + "%";
                ps.setString(1, like);
                ps.setString(2, like);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        }
        return list;
    }

    public Restaurant getRestaurantById(int id) throws SQLException {
        String sql = "SELECT * FROM restaurants WHERE id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
                return null;
            }
        }
    }

    private Restaurant mapRow(ResultSet rs) throws SQLException {
        Restaurant r = new Restaurant();
        r.setId(rs.getInt("id"));
        r.setName(rs.getString("name"));
        r.setCuisine(rs.getString("cuisine"));
        r.setRating(rs.getDouble("rating"));
        r.setImageUrl(rs.getString("image_url"));
        r.setDeliveryTime(rs.getString("delivery_time"));
        r.setAddress(rs.getString("address"));
        return r;
    }
}
