package com.foodorder.controller;

import com.foodorder.dao.OrderDAO;
import com.foodorder.model.Order;
import com.foodorder.model.User;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;

/** Customer order history, order detail (?id=) and cancellation of pending orders. */
@WebServlet("/orders")
public class OrderServlet extends BaseServlet {

    private final OrderDAO orderDAO = new OrderDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        User user = (User) req.getSession().getAttribute("user");
        try {
            int id = intParam(req, "id", 0);
            if (id > 0) {
                Order order = orderDAO.findById(id, user.getUserId()); // ownership enforced in SQL
                if (order == null) {
                    resp.sendError(HttpServletResponse.SC_NOT_FOUND);
                    return;
                }
                req.setAttribute("order", order);
                render(req, resp, "customer/order-detail");
            } else {
                req.setAttribute("orders", orderDAO.findByUser(user.getUserId()));
                render(req, resp, "customer/orders");
            }
        } catch (SQLException e) {
            throw new ServletException(e);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        User user = (User) req.getSession().getAttribute("user");
        int id = intParam(req, "orderId", 0);
        try {
            boolean ok = orderDAO.cancelByCustomer(id, user.getUserId());
            flash(req, ok ? "success" : "error",
                    ok ? "Order #" + id + " cancelled." : "Only pending orders can be cancelled.");
        } catch (SQLException e) {
            throw new ServletException(e);
        }
        redirect(req, resp, "/orders?id=" + id);
    }
}
