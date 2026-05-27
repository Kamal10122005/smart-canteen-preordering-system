package com.canteen.servlet;

import com.canteen.dao.UserDAO;
import com.canteen.model.User;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.IOException;
import java.io.PrintWriter;
import java.sql.SQLException;

/**
 * Authentication Servlet
 * POST /api/auth?action=login    → Login
 * POST /api/auth?action=register → Register
 */
@WebServlet("/api/auth")
public class AuthServlet extends HttpServlet {

    private final UserDAO userDAO = new UserDAO();

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        resp.setContentType("application/json");
        resp.setHeader("Access-Control-Allow-Origin", "*");
        PrintWriter out = resp.getWriter();

        String action = req.getParameter("action");
        StringBuilder sb = new StringBuilder();
        String line;
        while ((line = req.getReader().readLine()) != null) sb.append(line);
        String body = sb.toString();

        try {
            if ("login".equals(action)) {
                String email = extractJson(body, "email");
                String password = extractJson(body, "password");

                User user = userDAO.loginUser(email, password);
                if (user != null) {
                    // Create session
                    HttpSession session = req.getSession(true);
                    session.setAttribute("userId", user.getId());
                    session.setAttribute("userRole", user.getRole());
                    out.print("{\"success\":true,\"user\":" + user.toJson() + "}");
                } else {
                    resp.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                    out.print("{\"success\":false,\"message\":\"Invalid email or password\"}");
                }

            } else if ("register".equals(action)) {
                String email = extractJson(body, "email");

                if (userDAO.emailExists(email)) {
                    resp.setStatus(HttpServletResponse.SC_CONFLICT);
                    out.print("{\"success\":false,\"message\":\"Email already registered\"}");
                    return;
                }

                User newUser = new User();
                newUser.setName(extractJson(body, "name"));
                newUser.setEmail(email);
                newUser.setPassword(extractJson(body, "password"));
                newUser.setPhone(extractJson(body, "phone"));
                newUser.setRole("student");

                boolean created = userDAO.registerUser(newUser);
                if (created) {
                    out.print("{\"success\":true,\"message\":\"Registration successful\"}");
                } else {
                    resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
                    out.print("{\"success\":false,\"message\":\"Registration failed\"}");
                }

            } else if ("logout".equals(action)) {
                HttpSession session = req.getSession(false);
                if (session != null) session.invalidate();
                out.print("{\"success\":true,\"message\":\"Logged out\"}");

            } else {
                resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                out.print("{\"error\":\"Unknown action\"}");
            }

        } catch (SQLException e) {
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            out.print("{\"error\":\"Database error: " + e.getMessage() + "\"}");
        }
    }

    @Override
    protected void doOptions(HttpServletRequest req, HttpServletResponse resp) {
        resp.setHeader("Access-Control-Allow-Origin", "*");
        resp.setHeader("Access-Control-Allow-Methods", "POST, OPTIONS");
        resp.setHeader("Access-Control-Allow-Headers", "Content-Type");
        resp.setStatus(HttpServletResponse.SC_OK);
    }

    private String extractJson(String json, String key) {
        String pattern = "\"" + key + "\"";
        int idx = json.indexOf(pattern);
        if (idx < 0) return "";
        int colon = json.indexOf(":", idx);
        int start = json.indexOf("\"", colon + 1);
        int end = json.indexOf("\"", start + 1);
        if (start < 0 || end < 0) return "";
        return json.substring(start + 1, end);
    }
}
