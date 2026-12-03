package com.foodorder.filter;

import com.foodorder.model.User;
import jakarta.servlet.*;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;

/**
 * Access control. Public: /, /menu, /login, /register, /logout, static CSS.
 * Everything else requires a login; /admin/* additionally requires the ADMIN role.
 */
@WebFilter("/*")
public class AuthFilter implements Filter {

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse resp = (HttpServletResponse) response;
        req.setCharacterEncoding("UTF-8");

        String path = req.getServletPath();
        boolean isPublic = path.isEmpty() || path.equals("/") || path.equals("/menu") || path.equals("/login")
                || path.equals("/register") || path.equals("/logout") || path.startsWith("/css/");
        if (isPublic) {
            chain.doFilter(request, response);
            return;
        }

        HttpSession session = req.getSession(false);
        User user = session == null ? null : (User) session.getAttribute("user");
        if (user == null) {
            resp.sendRedirect(req.getContextPath() + "/login");
            return;
        }
        if (path.startsWith("/admin/") && !user.isAdmin()) {
            resp.sendError(HttpServletResponse.SC_FORBIDDEN);
            return;
        }
        if (user.isAdmin() && !path.startsWith("/admin/")) {
            // Admins manage the system; customer pages (cart/checkout/orders/addresses) are customer-only.
            resp.sendRedirect(req.getContextPath() + "/admin/orders");
            return;
        }
        chain.doFilter(request, response);
    }
}
