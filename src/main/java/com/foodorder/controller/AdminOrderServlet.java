package com.foodorder.controller;

import com.foodorder.dao.OrderDAO;
import com.foodorder.model.Order;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;
import java.util.Set;

@WebServlet("/admin/orders")
public class AdminOrderServlet extends BaseServlet {

    private static final Set<String> ORDER_STATUSES = Set.of("PENDING", "CONFIRMED", "PREPARING", "COMPLETED", "CANCELLED");
    private static final Set<String> PAYMENT_STATUSES = Set.of("PENDING", "PAID", "FAILED", "REFUNDED");
    private final OrderDAO orderDAO = new OrderDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        try {
            int id = intParam(req, "id", 0);
            if (id > 0) {
                Order o = orderDAO.findById(id, null);
                if (o == null) {
                    resp.sendError(HttpServletResponse.SC_NOT_FOUND);
                    return;
                }
                req.setAttribute("order", o);
                render(req, resp, "admin/order-detail");
            } else {
                req.setAttribute("orders", orderDAO.findAll());
                render(req, resp, "admin/orders");
            }
        } catch (SQLException e) {
            throw new ServletException(e);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        int id = intParam(req, "orderId", 0);
        try {
            String orderStatus = str(req, "orderStatus");
            String paymentStatus = str(req, "paymentStatus");
            if (ORDER_STATUSES.contains(orderStatus)) orderDAO.updateStatus(id, orderStatus);
            if (PAYMENT_STATUSES.contains(paymentStatus)) orderDAO.updatePaymentStatus(id, paymentStatus);
            flash(req, "success", "Order #" + id + " updated.");
        } catch (SQLException e) {
            throw new ServletException(e);
        }
        redirect(req, resp, "/admin/orders?id=" + id);
    }
}
