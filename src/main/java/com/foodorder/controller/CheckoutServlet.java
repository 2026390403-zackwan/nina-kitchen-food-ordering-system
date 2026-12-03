package com.foodorder.controller;

import com.foodorder.dao.AddressDAO;
import com.foodorder.dao.OrderDAO;
import com.foodorder.model.Address;
import com.foodorder.model.CartItem;
import com.foodorder.model.User;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;

@WebServlet("/checkout")
public class CheckoutServlet extends BaseServlet {

    private static final Set<String> METHODS = Set.of("CASH", "CARD", "ONLINE_BANKING", "EWALLET");
    private final AddressDAO addressDAO = new AddressDAO();
    private final OrderDAO orderDAO = new OrderDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        Map<Integer, CartItem> cart = CartServlet.cart(req.getSession());
        if (cart.isEmpty()) {
            redirect(req, resp, "/cart");
            return;
        }
        try {
            User user = (User) req.getSession().getAttribute("user");
            BigDecimal total = cart.values().stream().map(CartItem::getSubtotal)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            req.setAttribute("addresses", addressDAO.findByUser(user.getUserId()));
            req.setAttribute("cartItems", cart.values());
            req.setAttribute("cartTotal", total);
            render(req, resp, "customer/checkout");
        } catch (SQLException e) {
            throw new ServletException(e);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        Map<Integer, CartItem> cart = CartServlet.cart(req.getSession());
        if (cart.isEmpty()) {
            redirect(req, resp, "/cart");
            return;
        }
        User user = (User) req.getSession().getAttribute("user");
        String method = str(req, "paymentMethod");
        try {
            Address address = addressDAO.findByIdForUser(intParam(req, "addressId", 0), user.getUserId());
            if (address == null || !METHODS.contains(method)) {
                flash(req, "error", "Please choose a delivery address and a payment method.");
                redirect(req, resp, "/checkout");
                return;
            }
            int orderId = orderDAO.placeOrder(user.getUserId(), address.getAddressId(),
                    new ArrayList<CartItem>(cart.values()), method);
            cart.clear();
            flash(req, "success", "Order #" + orderId + " placed successfully.");
            redirect(req, resp, "/orders?id=" + orderId);
        } catch (OrderDAO.StockException e) {
            flash(req, "error", e.getMessage() + " Please adjust your cart.");
            redirect(req, resp, "/cart");
        } catch (SQLException e) {
            throw new ServletException(e);
        }
    }
}
