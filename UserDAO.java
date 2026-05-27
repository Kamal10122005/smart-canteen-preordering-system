package com.canteen.dao;

import com.canteen.model.User;
import com.canteen.util.DBConnection;

import java.sql.*;

/**
 * Data Access Object for Users
 */
public class UserDAO {

    private Connection getConnection() {
        return DBConnection.getInstance().getConnection();
    }

    /**
     * Register a new user
     */
    public boolean registerUser(User user) throws SQLException {
        String sql = "INSERT INTO users (name, email, password, phone, role) VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement stmt = getConnection().prepareStatement(sql)) {
            stmt.setString(1, user.getName());
            stmt.setString(2, user.getEmail());
            stmt.setString(3, hashPassword(user.getPassword())); // Hash before storing
            stmt.setString(4, user.getPhone());
            stmt.setString(5, user.getRole() != null ? user.getRole() : "student");
            return stmt.executeUpdate() > 0;
        }
    }

    /**
     * Authenticate user login
     */
    public User loginUser(String email, String password) throws SQLException {
        String sql = "SELECT * FROM users WHERE email = ?";
        try (PreparedStatement stmt = getConnection().prepareStatement(sql)) {
            stmt.setString(1, email);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    String storedHash = rs.getString("password");
                    if (verifyPassword(password, storedHash)) {
                        return mapUser(rs);
                    }
                }
            }
        }
        return null;
    }

    /**
     * Check if email already exists
     */
    public boolean emailExists(String email) throws SQLException {
        String sql = "SELECT COUNT(*) FROM users WHERE email = ?";
        try (PreparedStatement stmt = getConnection().prepareStatement(sql)) {
            stmt.setString(1, email);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) return rs.getInt(1) > 0;
            }
        }
        return false;
    }

    /**
     * Get user by ID
     */
    public User getUserById(int id) throws SQLException {
        String sql = "SELECT * FROM users WHERE id = ?";
        try (PreparedStatement stmt = getConnection().prepareStatement(sql)) {
            stmt.setInt(1, id);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) return mapUser(rs);
            }
        }
        return null;
    }

    // NOTE: In production use BCrypt library (org.mindrot:jbcrypt)
    // This is a simplified placeholder
    private String hashPassword(String password) {
        // Replace with: BCrypt.hashpw(password, BCrypt.gensalt())
        return "HASHED_" + password; // Placeholder - use BCrypt in production
    }

    private boolean verifyPassword(String rawPassword, String hashedPassword) {
        // Replace with: BCrypt.checkpw(rawPassword, hashedPassword)
        return hashedPassword.equals("HASHED_" + rawPassword); // Placeholder
    }

    private User mapUser(ResultSet rs) throws SQLException {
        User user = new User();
        user.setId(rs.getInt("id"));
        user.setName(rs.getString("name"));
        user.setEmail(rs.getString("email"));
        user.setPhone(rs.getString("phone"));
        user.setRole(rs.getString("role"));
        user.setCreatedAt(rs.getTimestamp("created_at"));
        return user;
    }
}
