package com.canteen.dao;

import com.canteen.model.Order;
import com.canteen.util.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object for Orders
 */
public class OrderDAO {

    private Connection getConnection() {
        return DBConnection.getInstance().getConnection();
    }

    /**
     * Place a new order
     */
    public Order placeOrder(Order order) throws SQLException {
        Connection conn = getConnection();
        conn.setAutoCommit(false); // Begin transaction

        try {
            // Insert order
            String orderSql = "INSERT INTO orders (user_id, order_number, total_amount, " +
                               "pickup_time, special_instructions, payment_method) VALUES (?, ?, ?, ?, ?, ?)";

            try (PreparedStatement stmt = conn.prepareStatement(orderSql, Statement.RETURN_GENERATED_KEYS)) {
                String orderNumber = "ORD" + System.currentTimeMillis();
                stmt.setInt(1, order.getUserId());
                stmt.setString(2, orderNumber);
                stmt.setDouble(3, order.getTotalAmount());
                stmt.setTimestamp(4, order.getPickupTime());
                stmt.setString(5, order.getSpecialInstructions());
                stmt.setString(6, order.getPaymentMethod() != null ? order.getPaymentMethod() : "cash");
                stmt.executeUpdate();

                ResultSet keys = stmt.getGeneratedKeys();
                if (keys.next()) {
                    order.setId(keys.getInt(1));
                    order.setOrderNumber(orderNumber);
                    order.setStatus("pending");
                }
            }

            // Insert order items
            String itemSql = "INSERT INTO order_items (order_id, menu_item_id, quantity, unit_price, subtotal) " +
                             "VALUES (?, ?, ?, ?, ?)";
            try (PreparedStatement stmt = conn.prepareStatement(itemSql)) {
                for (Order.OrderItem item : order.getItems()) {
                    stmt.setInt(1, order.getId());
                    stmt.setInt(2, item.getMenuItemId());
                    stmt.setInt(3, item.getQuantity());
                    stmt.setDouble(4, item.getUnitPrice());
                    stmt.setDouble(5, item.getSubtotal());
                    stmt.addBatch();
                }
                stmt.executeBatch();
            }

            // Clear cart after placing order
            String clearCartSql = "DELETE FROM cart WHERE user_id = ?";
            try (PreparedStatement stmt = conn.prepareStatement(clearCartSql)) {
                stmt.setInt(1, order.getUserId());
                stmt.executeUpdate();
            }

            conn.commit();
            return order;

        } catch (SQLException e) {
            conn.rollback();
            throw e;
        } finally {
            conn.setAutoCommit(true);
        }
    }

    /**
     * Get orders for a specific user
     */
    public List<Order> getOrdersByUser(int userId) throws SQLException {
        List<Order> orders = new ArrayList<>();
        String sql = "SELECT o.*, u.name AS user_name FROM orders o " +
                     "JOIN users u ON o.user_id = u.id WHERE o.user_id = ? " +
                     "ORDER BY o.created_at DESC";

        try (PreparedStatement stmt = getConnection().prepareStatement(sql)) {
            stmt.setInt(1, userId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    orders.add(mapOrder(rs));
                }
            }
        }
        return orders;
    }

    /**
     * Get all orders (admin view)
     */
    public List<Order> getAllOrders() throws SQLException {
        List<Order> orders = new ArrayList<>();
        String sql = "SELECT o.*, u.name AS user_name FROM orders o " +
                     "JOIN users u ON o.user_id = u.id ORDER BY o.created_at DESC";

        try (PreparedStatement stmt = getConnection().prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                orders.add(mapOrder(rs));
            }
        }
        return orders;
    }

    /**
     * Get order by ID
     */
    public Order getOrderById(int orderId) throws SQLException {
        String sql = "SELECT o.*, u.name AS user_name FROM orders o " +
                     "JOIN users u ON o.user_id = u.id WHERE o.id = ?";

        try (PreparedStatement stmt = getConnection().prepareStatement(sql)) {
            stmt.setInt(1, orderId);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    Order order = mapOrder(rs);
                    order.setItems(getOrderItems(orderId));
                    return order;
                }
            }
        }
        return null;
    }

    /**
     * Update order status (admin)
     */
    public boolean updateOrderStatus(int orderId, String status) throws SQLException {
        String sql = "UPDATE orders SET status = ? WHERE id = ?";
        try (PreparedStatement stmt = getConnection().prepareStatement(sql)) {
            stmt.setString(1, status);
            stmt.setInt(2, orderId);
            return stmt.executeUpdate() > 0;
        }
    }

    /**
     * Cancel order
     */
    public boolean cancelOrder(int orderId, int userId) throws SQLException {
        String sql = "UPDATE orders SET status = 'cancelled' WHERE id = ? AND user_id = ? AND status = 'pending'";
        try (PreparedStatement stmt = getConnection().prepareStatement(sql)) {
            stmt.setInt(1, orderId);
            stmt.setInt(2, userId);
            return stmt.executeUpdate() > 0;
        }
    }

    private List<Order.OrderItem> getOrderItems(int orderId) throws SQLException {
        List<Order.OrderItem> items = new ArrayList<>();
        String sql = "SELECT oi.*, mi.name AS menu_item_name FROM order_items oi " +
                     "JOIN menu_items mi ON oi.menu_item_id = mi.id WHERE oi.order_id = ?";

        try (PreparedStatement stmt = getConnection().prepareStatement(sql)) {
            stmt.setInt(1, orderId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    Order.OrderItem item = new Order.OrderItem();
                    item.setMenuItemId(rs.getInt("menu_item_id"));
                    item.setMenuItemName(rs.getString("menu_item_name"));
                    item.setQuantity(rs.getInt("quantity"));
                    item.setUnitPrice(rs.getDouble("unit_price"));
                    item.setSubtotal(rs.getDouble("subtotal"));
                    items.add(item);
                }
            }
        }
        return items;
    }

    private Order mapOrder(ResultSet rs) throws SQLException {
        Order order = new Order();
        order.setId(rs.getInt("id"));
        order.setUserId(rs.getInt("user_id"));
        order.setUserName(rs.getString("user_name"));
        order.setOrderNumber(rs.getString("order_number"));
        order.setStatus(rs.getString("status"));
        order.setTotalAmount(rs.getDouble("total_amount"));
        order.setPickupTime(rs.getTimestamp("pickup_time"));
        order.setSpecialInstructions(rs.getString("special_instructions"));
        order.setPaymentMethod(rs.getString("payment_method"));
        order.setPaymentStatus(rs.getString("payment_status"));
        order.setCreatedAt(rs.getTimestamp("created_at"));
        return order;
    }
}
