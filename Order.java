package com.canteen.model;

import java.sql.Timestamp;
import java.util.List;

/**
 * Order Model - Maps to orders table
 */
public class Order {
    private int id;
    private int userId;
    private String userName;
    private String orderNumber;
    private String status;
    private double totalAmount;
    private Timestamp pickupTime;
    private String specialInstructions;
    private String paymentMethod;
    private String paymentStatus;
    private Timestamp createdAt;
    private List<OrderItem> items;

    public Order() {}

    // Inner class for order items
    public static class OrderItem {
        private int menuItemId;
        private String menuItemName;
        private int quantity;
        private double unitPrice;
        private double subtotal;

        public OrderItem() {}

        public OrderItem(int menuItemId, int quantity, double unitPrice) {
            this.menuItemId = menuItemId;
            this.quantity = quantity;
            this.unitPrice = unitPrice;
            this.subtotal = quantity * unitPrice;
        }

        public int getMenuItemId() { return menuItemId; }
        public void setMenuItemId(int menuItemId) { this.menuItemId = menuItemId; }

        public String getMenuItemName() { return menuItemName; }
        public void setMenuItemName(String menuItemName) { this.menuItemName = menuItemName; }

        public int getQuantity() { return quantity; }
        public void setQuantity(int quantity) { this.quantity = quantity; }

        public double getUnitPrice() { return unitPrice; }
        public void setUnitPrice(double unitPrice) { this.unitPrice = unitPrice; }

        public double getSubtotal() { return subtotal; }
        public void setSubtotal(double subtotal) { this.subtotal = subtotal; }

        public String toJson() {
            return String.format(
                "{\"menuItemId\":%d,\"menuItemName\":\"%s\",\"quantity\":%d," +
                "\"unitPrice\":%.2f,\"subtotal\":%.2f}",
                menuItemId, menuItemName, quantity, unitPrice, subtotal
            );
        }
    }

    // Getters and Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }

    public String getUserName() { return userName; }
    public void setUserName(String userName) { this.userName = userName; }

    public String getOrderNumber() { return orderNumber; }
    public void setOrderNumber(String orderNumber) { this.orderNumber = orderNumber; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public double getTotalAmount() { return totalAmount; }
    public void setTotalAmount(double totalAmount) { this.totalAmount = totalAmount; }

    public Timestamp getPickupTime() { return pickupTime; }
    public void setPickupTime(Timestamp pickupTime) { this.pickupTime = pickupTime; }

    public String getSpecialInstructions() { return specialInstructions; }
    public void setSpecialInstructions(String instructions) { this.specialInstructions = instructions; }

    public String getPaymentMethod() { return paymentMethod; }
    public void setPaymentMethod(String paymentMethod) { this.paymentMethod = paymentMethod; }

    public String getPaymentStatus() { return paymentStatus; }
    public void setPaymentStatus(String paymentStatus) { this.paymentStatus = paymentStatus; }

    public Timestamp getCreatedAt() { return createdAt; }
    public void setCreatedAt(Timestamp createdAt) { this.createdAt = createdAt; }

    public List<OrderItem> getItems() { return items; }
    public void setItems(List<OrderItem> items) { this.items = items; }

    public String generateOrderNumber() {
        return "ORD" + System.currentTimeMillis();
    }
}
