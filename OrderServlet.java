package com.canteen.servlet;

import com.canteen.dao.OrderDAO;
import com.canteen.model.Order;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.IOException;
import java.io.PrintWriter;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * REST API Servlet for Orders
 * Endpoints:
 *   GET  /api/orders              → All orders (admin) or user orders
 *   GET  /api/orders?id=1         → Single order details
 *   POST /api/orders              → Place new order
 *   PUT  /api/orders?id=1&status= → Update status (admin)
 *   DELETE /api/orders?id=1       → Cancel order
 */
@WebServlet("/api/orders")
public class OrderServlet extends HttpServlet {

    private final OrderDAO orderDAO = new OrderDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        resp.setContentType("application/json");
        resp.setHeader("Access-Control-Allow-Origin", "*");
        PrintWriter out = resp.getWriter();

        try {
            String idParam = req.getParameter("id");
            String userIdParam = req.getParameter("userId");

            if (idParam != null) {
                Order order = orderDAO.getOrderById(Integer.parseInt(idParam));
                if (order != null) {
                    out.print(orderToJson(order));
                } else {
                    resp.setStatus(HttpServletResponse.SC_NOT_FOUND);
                    out.print("{\"error\":\"Order not found\"}");
                }

            } else if (userIdParam != null) {
                List<Order> orders = orderDAO.getOrdersByUser(Integer.parseInt(userIdParam));
                out.print(ordersToJson(orders));

            } else {
                List<Order> orders = orderDAO.getAllOrders();
                out.print(ordersToJson(orders));
            }

        } catch (SQLException e) {
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            out.print("{\"error\":\"" + e.getMessage() + "\"}");
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        resp.setContentType("application/json");
        resp.setHeader("Access-Control-Allow-Origin", "*");
        PrintWriter out = resp.getWriter();

        StringBuilder sb = new StringBuilder();
        String line;
        while ((line = req.getReader().readLine()) != null) sb.append(line);

        try {
            String body = sb.toString();
            Order order = new Order();
            order.setUserId(Integer.parseInt(extractJson(body, "userId")));
            order.setTotalAmount(Double.parseDouble(extractJson(body, "totalAmount")));
            order.setSpecialInstructions(extractJson(body, "specialInstructions"));
            order.setPaymentMethod(extractJson(body, "paymentMethod"));

            String pickupTimeStr = extractJson(body, "pickupTime");
            if (!pickupTimeStr.isEmpty()) {
                order.setPickupTime(Timestamp.valueOf(pickupTimeStr));
            }

            // Parse order items
            List<Order.OrderItem> items = parseOrderItems(body);
            order.setItems(items);

            Order placed = orderDAO.placeOrder(order);
            resp.setStatus(HttpServletResponse.SC_CREATED);
            out.print("{\"success\":true,\"orderId\":" + placed.getId() +
                      ",\"orderNumber\":\"" + placed.getOrderNumber() + "\"}");

        } catch (SQLException e) {
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            out.print("{\"error\":\"" + e.getMessage() + "\"}");
        }
    }

    @Override
    protected void doPut(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        resp.setContentType("application/json");
        resp.setHeader("Access-Control-Allow-Origin", "*");
        PrintWriter out = resp.getWriter();

        String idParam = req.getParameter("id");
        String status = req.getParameter("status");

        if (idParam == null || status == null) {
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            out.print("{\"error\":\"Missing id or status parameter\"}");
            return;
        }

        try {
            boolean updated = orderDAO.updateOrderStatus(Integer.parseInt(idParam), status);
            if (updated) {
                out.print("{\"success\":true,\"message\":\"Order status updated\"}");
            } else {
                resp.setStatus(HttpServletResponse.SC_NOT_FOUND);
                out.print("{\"success\":false,\"message\":\"Order not found\"}");
            }
        } catch (SQLException e) {
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            out.print("{\"error\":\"" + e.getMessage() + "\"}");
        }
    }

    @Override
    protected void doDelete(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        resp.setContentType("application/json");
        resp.setHeader("Access-Control-Allow-Origin", "*");
        PrintWriter out = resp.getWriter();

        String idParam = req.getParameter("id");
        String userIdParam = req.getParameter("userId");

        if (idParam == null || userIdParam == null) {
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            out.print("{\"error\":\"Missing parameters\"}");
            return;
        }

        try {
            boolean cancelled = orderDAO.cancelOrder(
                Integer.parseInt(idParam), Integer.parseInt(userIdParam));
            if (cancelled) {
                out.print("{\"success\":true,\"message\":\"Order cancelled\"}");
            } else {
                resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                out.print("{\"success\":false,\"message\":\"Cannot cancel this order\"}");
            }
        } catch (SQLException e) {
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            out.print("{\"error\":\"" + e.getMessage() + "\"}");
        }
    }

    @Override
    protected void doOptions(HttpServletRequest req, HttpServletResponse resp) {
        resp.setHeader("Access-Control-Allow-Origin", "*");
        resp.setHeader("Access-Control-Allow-Methods", "GET, POST, PUT, DELETE, OPTIONS");
        resp.setHeader("Access-Control-Allow-Headers", "Content-Type, Authorization");
        resp.setStatus(HttpServletResponse.SC_OK);
    }

    private List<Order.OrderItem> parseOrderItems(String body) {
        List<Order.OrderItem> items = new ArrayList<>();
        int start = body.indexOf("\"items\"");
        if (start < 0) return items;
        int arrStart = body.indexOf("[", start);
        int arrEnd = body.lastIndexOf("]");
        if (arrStart < 0 || arrEnd < 0) return items;

        String arr = body.substring(arrStart + 1, arrEnd);
        String[] parts = arr.split("\\},\\s*\\{");

        for (String part : parts) {
            try {
                Order.OrderItem item = new Order.OrderItem();
                item.setMenuItemId(Integer.parseInt(extractJson("{" + part + "}", "menuItemId")));
                item.setQuantity(Integer.parseInt(extractJson("{" + part + "}", "quantity")));
                item.setUnitPrice(Double.parseDouble(extractJson("{" + part + "}", "unitPrice")));
                item.setSubtotal(item.getQuantity() * item.getUnitPrice());
                items.add(item);
            } catch (Exception ignored) {}
        }
        return items;
    }

    private String orderToJson(Order order) {
        return String.format(
            "{\"id\":%d,\"orderNumber\":\"%s\",\"userId\":%d,\"userName\":\"%s\"," +
            "\"status\":\"%s\",\"totalAmount\":%.2f,\"paymentMethod\":\"%s\"," +
            "\"paymentStatus\":\"%s\",\"createdAt\":\"%s\"}",
            order.getId(), order.getOrderNumber(), order.getUserId(), order.getUserName(),
            order.getStatus(), order.getTotalAmount(),
            order.getPaymentMethod() != null ? order.getPaymentMethod() : "cash",
            order.getPaymentStatus() != null ? order.getPaymentStatus() : "pending",
            order.getCreatedAt()
        );
    }

    private String ordersToJson(List<Order> orders) {
        StringBuilder json = new StringBuilder("[");
        for (int i = 0; i < orders.size(); i++) {
            json.append(orderToJson(orders.get(i)));
            if (i < orders.size() - 1) json.append(",");
        }
        json.append("]");
        return json.toString();
    }

    private String extractJson(String json, String key) {
        String pattern = "\"" + key + "\"";
        int idx = json.indexOf(pattern);
        if (idx < 0) return "";
        int colon = json.indexOf(":", idx);
        int start = json.indexOf("\"", colon + 1);
        int end = json.indexOf("\"", start + 1);
        if (start < 0 || end < 0) {
            int numEnd = json.indexOf(",", colon + 1);
            if (numEnd < 0) numEnd = json.indexOf("}", colon + 1);
            return json.substring(colon + 1, numEnd).trim();
        }
        return json.substring(start + 1, end);
    }
}
