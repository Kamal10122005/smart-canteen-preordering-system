package com.canteen.dao;

import com.canteen.model.MenuItem;
import com.canteen.util.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object for Menu Items
 */
public class MenuItemDAO {

    private Connection getConnection() {
        return DBConnection.getInstance().getConnection();
    }

    /**
     * Fetch all available menu items with category names
     */
    public List<MenuItem> getAllMenuItems() throws SQLException {
        List<MenuItem> items = new ArrayList<>();
        String sql = "SELECT m.*, c.name AS category_name FROM menu_items m " +
                     "LEFT JOIN categories c ON m.category_id = c.id " +
                     "WHERE m.is_available = TRUE ORDER BY c.id, m.name";

        try (PreparedStatement stmt = getConnection().prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                items.add(mapResultSet(rs));
            }
        }
        return items;
    }

    /**
     * Fetch menu items by category
     */
    public List<MenuItem> getMenuItemsByCategory(int categoryId) throws SQLException {
        List<MenuItem> items = new ArrayList<>();
        String sql = "SELECT m.*, c.name AS category_name FROM menu_items m " +
                     "LEFT JOIN categories c ON m.category_id = c.id " +
                     "WHERE m.category_id = ? AND m.is_available = TRUE ORDER BY m.name";

        try (PreparedStatement stmt = getConnection().prepareStatement(sql)) {
            stmt.setInt(1, categoryId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    items.add(mapResultSet(rs));
                }
            }
        }
        return items;
    }

    /**
     * Fetch a single menu item by ID
     */
    public MenuItem getMenuItemById(int id) throws SQLException {
        String sql = "SELECT m.*, c.name AS category_name FROM menu_items m " +
                     "LEFT JOIN categories c ON m.category_id = c.id WHERE m.id = ?";

        try (PreparedStatement stmt = getConnection().prepareStatement(sql)) {
            stmt.setInt(1, id);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return mapResultSet(rs);
                }
            }
        }
        return null;
    }

    /**
     * Add a new menu item (admin)
     */
    public boolean addMenuItem(MenuItem item) throws SQLException {
        String sql = "INSERT INTO menu_items (category_id, name, description, price, " +
                     "is_available, prep_time_mins, calories, is_veg) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

        try (PreparedStatement stmt = getConnection().prepareStatement(sql)) {
            stmt.setInt(1, item.getCategoryId());
            stmt.setString(2, item.getName());
            stmt.setString(3, item.getDescription());
            stmt.setDouble(4, item.getPrice());
            stmt.setBoolean(5, item.isAvailable());
            stmt.setInt(6, item.getPrepTimeMins());
            stmt.setInt(7, item.getCalories());
            stmt.setBoolean(8, item.isVeg());
            return stmt.executeUpdate() > 0;
        }
    }

    /**
     * Update menu item availability
     */
    public boolean updateAvailability(int itemId, boolean available) throws SQLException {
        String sql = "UPDATE menu_items SET is_available = ? WHERE id = ?";
        try (PreparedStatement stmt = getConnection().prepareStatement(sql)) {
            stmt.setBoolean(1, available);
            stmt.setInt(2, itemId);
            return stmt.executeUpdate() > 0;
        }
    }

    /**
     * Search menu items by name
     */
    public List<MenuItem> searchMenuItems(String keyword) throws SQLException {
        List<MenuItem> items = new ArrayList<>();
        String sql = "SELECT m.*, c.name AS category_name FROM menu_items m " +
                     "LEFT JOIN categories c ON m.category_id = c.id " +
                     "WHERE m.is_available = TRUE AND " +
                     "(m.name LIKE ? OR m.description LIKE ?) ORDER BY m.name";

        try (PreparedStatement stmt = getConnection().prepareStatement(sql)) {
            String pattern = "%" + keyword + "%";
            stmt.setString(1, pattern);
            stmt.setString(2, pattern);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    items.add(mapResultSet(rs));
                }
            }
        }
        return items;
    }

    private MenuItem mapResultSet(ResultSet rs) throws SQLException {
        MenuItem item = new MenuItem();
        item.setId(rs.getInt("id"));
        item.setCategoryId(rs.getInt("category_id"));
        item.setCategoryName(rs.getString("category_name"));
        item.setName(rs.getString("name"));
        item.setDescription(rs.getString("description"));
        item.setPrice(rs.getDouble("price"));
        item.setAvailable(rs.getBoolean("is_available"));
        item.setPrepTimeMins(rs.getInt("prep_time_mins"));
        item.setCalories(rs.getInt("calories"));
        item.setVeg(rs.getBoolean("is_veg"));
        item.setImageUrl(rs.getString("image_url"));
        return item;
    }
}
