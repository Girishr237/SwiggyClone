package com.swiggyclone.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import com.swiggyclone.model.MenuItem;
import com.swiggyclone.util.DBConnection;

public class MenuDAO {

    public List<MenuItem> getMenuByRestaurant(int restaurantId) throws SQLException {
        List<MenuItem> list = new ArrayList<>();
        String sql = "SELECT * FROM menu_items WHERE restaurant_id = ? ORDER BY category, name";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, restaurantId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    MenuItem m = new MenuItem();
                    m.setId(rs.getInt("id"));
                    m.setRestaurantId(rs.getInt("restaurant_id"));
                    m.setName(rs.getString("name"));
                    m.setDescription(rs.getString("description"));
                    m.setPrice(rs.getDouble("price"));
                    m.setImageUrl(rs.getString("image_url"));
                    m.setCategory(rs.getString("category"));
                    m.setVeg(rs.getInt("is_veg") == 1);
                    list.add(m);
                }
            }
        }
        return list;
    }

    public MenuItem getMenuItemById(int id) throws SQLException {
        String sql = "SELECT * FROM menu_items WHERE id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    MenuItem m = new MenuItem();
                    m.setId(rs.getInt("id"));
                    m.setRestaurantId(rs.getInt("restaurant_id"));
                    m.setName(rs.getString("name"));
                    m.setDescription(rs.getString("description"));
                    m.setPrice(rs.getDouble("price"));
                    m.setImageUrl(rs.getString("image_url"));
                    m.setCategory(rs.getString("category"));
                    m.setVeg(rs.getInt("is_veg") == 1);
                    return m;
                }
                return null;
            }
        }
    }
}
