package com.foodorder.controller;

import com.foodorder.dao.ProductDAO;
import com.foodorder.model.CartItem;
import com.foodorder.model.Product;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.LinkedHashMap;
import java.util.Map;

/** Session cart. Prices shown here are indicative; the real price is re-read from the DB at checkout. */
@WebServlet("/cart")
public class CartServlet extends BaseServlet {

    private final ProductDAO productDAO = new ProductDAO();

    @SuppressWarnings("unchecked")
    public static Map<Integer, CartItem> cart(HttpSession session) {
        Map<Integer, CartItem> cart = (Map<Integer, CartItem>) session.getAttribute("cart");
        if (cart == null) {
            cart = new LinkedHashMap<>();
            session.setAttribute("cart", cart);
        }
        return cart;
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        Map<Integer, CartItem> cart = cart(req.getSession());
        BigDecimal total = cart.values().stream().map(CartItem::getSubtotal).reduce(BigDecimal.ZERO, BigDecimal::add);
        req.setAttribute("cartItems", cart.values());
        req.setAttribute("cartTotal", total);
        render(req, resp, "customer/cart");
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        Map<Integer, CartItem> cart = cart(req.getSession());
        String action = str(req, "action");
        int productId = intParam(req, "productId", 0);
        try {
            switch (action) {
                case "add" -> {
                    Product p = productDAO.findById(productId);
                    int qty = Math.max(1, intParam(req, "quantity", 1));
                    if (p == null || !p.isOrderable()) {
                        flash(req, "error", "That item is not available.");
                        redirect(req, resp, "/menu");
                        return;
                    }
                    CartItem existing = cart.get(productId);
                    int newQty = Math.min(p.getStockQuantity(), (existing == null ? 0 : existing.getQuantity()) + qty);
                    cart.put(productId, new CartItem(p, newQty));
                    flash(req, "success", "Added " + p.getProductName() + " to your cart.");
                    redirect(req, resp, "/menu");
                    return;
                }
                case "update" -> {
                    CartItem item = cart.get(productId);
                    int qty = intParam(req, "quantity", 1);
                    if (item != null) {
                        if (qty <= 0) cart.remove(productId);
                        else item.setQuantity(Math.min(qty, item.getProduct().getStockQuantity()));
                    }
                }
                case "remove" -> cart.remove(productId);
                case "clear" -> cart.clear();
                default -> { }
            }
        } catch (SQLException e) {
            throw new ServletException(e);
        }
        redirect(req, resp, "/cart");
    }
}
