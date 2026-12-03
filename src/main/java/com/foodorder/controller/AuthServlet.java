package com.foodorder.controller;

import com.foodorder.dao.UserDAO;
import com.foodorder.model.User;
import com.foodorder.util.PasswordUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.sql.SQLException;

@WebServlet(urlPatterns = {"/login", "/register", "/logout"})
public class AuthServlet extends BaseServlet {

    private final UserDAO userDAO = new UserDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        switch (req.getServletPath()) {
            case "/register" -> render(req, resp, "register");
            case "/logout" -> {
                HttpSession s = req.getSession(false);
                if (s != null) s.invalidate();
                redirect(req, resp, "/login");
            }
            default -> render(req, resp, "login");
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        try {
            if ("/register".equals(req.getServletPath())) register(req, resp);
            else login(req, resp);
        } catch (SQLException e) {
            throw new ServletException(e);
        }
    }

    private void login(HttpServletRequest req, HttpServletResponse resp)
            throws SQLException, ServletException, IOException {
        String email = str(req, "email");
        User u = userDAO.findByEmail(email);
        if (u == null || !PasswordUtil.verify(req.getParameter("password") == null ? "" : req.getParameter("password"),
                u.getPasswordHash())) {
            req.setAttribute("error", "Invalid email or password.");
            req.setAttribute("email", email);
            render(req, resp, "login");
            return;
        }
        // Prevent session fixation: new session id after authentication.
        HttpSession old = req.getSession(false);
        if (old != null) old.invalidate();
        HttpSession session = req.getSession(true);
        u.setPasswordHash(null);
        session.setAttribute("user", u);
        redirect(req, resp, u.isAdmin() ? "/admin/orders" : "/menu");
    }

    private void register(HttpServletRequest req, HttpServletResponse resp)
            throws SQLException, ServletException, IOException {
        String name = str(req, "name");
        String email = str(req, "email");
        String phone = str(req, "phone");
        String password = req.getParameter("password") == null ? "" : req.getParameter("password");

        String error = null;
        if (name.isEmpty() || email.isEmpty()) error = "Name and email are required.";
        else if (!email.matches("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$")) error = "Please enter a valid email.";
        else if (password.length() < 8) error = "Password must be at least 8 characters.";
        else if (userDAO.findByEmail(email) != null) error = "That email is already registered.";

        if (error != null) {
            req.setAttribute("error", error);
            req.setAttribute("name", name);
            req.setAttribute("email", email);
            req.setAttribute("phone", phone);
            render(req, resp, "register");
            return;
        }
        User u = new User();
        u.setUserName(name);
        u.setUserEmail(email);
        u.setUserPhone(phone);
        u.setUserRole("CUSTOMER"); // role is never taken from the request
        u.setPasswordHash(PasswordUtil.hash(password));
        userDAO.insert(u);
        flash(req, "success", "Account created. Please log in.");
        redirect(req, resp, "/login");
    }
}
