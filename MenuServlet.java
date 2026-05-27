package com.canteen.servlet;

import com.canteen.dao.MenuItemDAO;
import com.canteen.model.MenuItem;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.IOException;
import java.io.PrintWriter;
import java.sql.SQLException;
import java.util.List;

/**
 * REST API Servlet for Menu Items
 * Endpoints:
 *   GET  /api/menu          → All menu items
 *   GET  /api/menu?cat=1    → By category
 *   GET  /api/menu?search=x → Search
 *   GET  /api/menu?id=1     → Single item
 *   POST /api/menu          → Add item (admin)
 */
@WebServlet("/api/menu")
public class MenuServlet extends HttpServlet {

    private final MenuItemDAO menuItemDAO = new MenuItemDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        resp.setContentType("application/json");
        resp.setCharacterEncoding("UTF-8");
        resp.setHeader("Access-Control-Allow-Origin", "*");

        PrintWriter out = resp.getWriter();

        try {
            String idParam = req.getParameter("id");
            String catParam = req.getParameter("cat");
            String searchParam = req.getParameter("search");

            if (idParam != null) {
                // Single item
                MenuItem item = menuItemDAO.getMenuItemById(Integer.parseInt(idParam));
                if (item != null) {
                    out.print(item.toJson());
                } else {
                    resp.setStatus(HttpServletResponse.SC_NOT_FOUND);
                    out.print("{\"error\":\"Item not found\"}");
                }

            } else if (catParam != null) {
                // By category
                List<MenuItem> items = menuItemDAO.getMenuItemsByCategory(Integer.parseInt(catParam));
                out.print(itemsToJson(items));

            } else if (searchParam != null) {
                // Search
                List<MenuItem> items = menuItemDAO.searchMenuItems(searchParam);
                out.print(itemsToJson(items));

            } else {
                // All items
                List<MenuItem> items = menuItemDAO.getAllMenuItems();
                out.print(itemsToJson(items));
            }

        } catch (SQLException e) {
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            out.print("{\"error\":\"Database error: " + e.getMessage() + "\"}");
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        resp.setContentType("application/json");
        resp.setHeader("Access-Control-Allow-Origin", "*");
        PrintWriter out = resp.getWriter();

        // Read JSON body
        StringBuilder sb = new StringBuilder();
        String line;
        while ((line = req.getReader().readLine()) != null) {
            sb.append(line);
        }

        try {
            // Parse JSON manually (or use Gson library in production)
            String body = sb.toString();
            MenuItem item = new MenuItem();
            item.setName(extractJson(body, "name"));
            item.setDescription(extractJson(body, "description"));
            item.setPrice(Double.parseDouble(extractJson(body, "price")));
            item.setCategoryId(Integer.parseInt(extractJson(body, "categoryId")));
            item.setPrepTimeMins(Integer.parseInt(extractJson(body, "prepTimeMins")));
            item.setCalories(Integer.parseInt(extractJson(body, "calories")));
            item.setVeg(Boolean.parseBoolean(extractJson(body, "isVeg")));
            item.setAvailable(true);

            boolean created = menuItemDAO.addMenuItem(item);
            if (created) {
                resp.setStatus(HttpServletResponse.SC_CREATED);
                out.print("{\"success\":true,\"message\":\"Menu item added successfully\"}");
            } else {
                resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                out.print("{\"success\":false,\"message\":\"Failed to add item\"}");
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

    private String itemsToJson(List<MenuItem> items) {
        StringBuilder json = new StringBuilder("[");
        for (int i = 0; i < items.size(); i++) {
            json.append(items.get(i).toJson());
            if (i < items.size() - 1) json.append(",");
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
            // numeric/boolean value
            int numEnd = json.indexOf(",", colon + 1);
            if (numEnd < 0) numEnd = json.indexOf("}", colon + 1);
            return json.substring(colon + 1, numEnd).trim();
        }
        return json.substring(start + 1, end);
    }
}
