package com.foodorder.dao;

import com.foodorder.model.*;
import com.foodorder.util.DBUtil;
import java.math.BigDecimal;
import java.sql.*;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

public class OrderDAO {

    /** Thrown when stock is insufficient at checkout time. */
    public static class StockException extends Exception {
        public StockException(String msg) { super(msg); }
    }

    private static final String SELECT =
            "SELECT o.*, u.user_name, a.street, a.postal_code, a.city, a.state, a.country "
            + "FROM orders o JOIN users u ON u.user_id = o.user_id JOIN address a ON a.address_id = o.address_id ";

    /**
     * Places an order in a single transaction: locks each product row, checks stock, decrements it,
     * snapshots the price into ORDER_ITEM, computes the total and creates the PAYMENT row.
     */
    public int placeOrder(int userId, int addressId, List<CartItem> cart, String paymentMethod)
            throws SQLException, StockException {
        try (Connection c = DBUtil.getConnection()) {
            c.setAutoCommit(false);
            try {
                int orderId;
                try (PreparedStatement ps = c.prepareStatement(
                        "INSERT INTO orders (user_id, address_id, order_date, order_time, order_status, total_amount) "
                        + "VALUES (?,?,?,?, 'PENDING', 0) RETURNING order_id")) {
                    ps.setInt(1, userId);
                    ps.setInt(2, addressId);
                    ps.setDate(3, Date.valueOf(LocalDate.now()));
                    ps.setTime(4, Time.valueOf(LocalTime.now()));
                    try (ResultSet rs = ps.executeQuery()) {
                        rs.next();
                        orderId = rs.getInt(1);
                    }
                }

                BigDecimal total = BigDecimal.ZERO;
                for (CartItem item : cart) {
                    BigDecimal price;
                    String name;
                    try (PreparedStatement ps = c.prepareStatement(
                            "SELECT product_name, current_unit_price, stock_quantity, availability_status "
                            + "FROM product WHERE product_id = ? FOR UPDATE")) {
                        ps.setInt(1, item.getProduct().getProductId());
                        try (ResultSet rs = ps.executeQuery()) {
                            if (!rs.next()) throw new StockException("A product in your cart no longer exists.");
                            name = rs.getString("product_name");
                            price = rs.getBigDecimal("current_unit_price");
                            if (!"AVAILABLE".equals(rs.getString("availability_status"))
                                    || rs.getInt("stock_quantity") < item.getQuantity()) {
                                throw new StockException("Not enough stock for \"" + name + "\".");
                            }
                        }
                    }
                    try (PreparedStatement ps = c.prepareStatement(
                            "UPDATE product SET stock_quantity = stock_quantity - ? WHERE product_id = ?")) {
                        ps.setInt(1, item.getQuantity());
                        ps.setInt(2, item.getProduct().getProductId());
                        ps.executeUpdate();
                    }
                    try (PreparedStatement ps = c.prepareStatement(
                            "INSERT INTO order_item (order_id, product_id, order_quantity, unit_price_at_order) "
                            + "VALUES (?,?,?,?)")) {
                        ps.setInt(1, orderId);
                        ps.setInt(2, item.getProduct().getProductId());
                        ps.setInt(3, item.getQuantity());
                        ps.setBigDecimal(4, price);
                        ps.executeUpdate();
                    }
                    total = total.add(price.multiply(BigDecimal.valueOf(item.getQuantity())));
                }

                try (PreparedStatement ps = c.prepareStatement("UPDATE orders SET total_amount = ? WHERE order_id = ?")) {
                    ps.setBigDecimal(1, total);
                    ps.setInt(2, orderId);
                    ps.executeUpdate();
                }
                try (PreparedStatement ps = c.prepareStatement(
                        "INSERT INTO payment (order_id, payment_date, payment_time, payment_method, payment_status) "
                        + "VALUES (?,?,?,?, 'PENDING')")) {
                    ps.setInt(1, orderId);
                    ps.setDate(2, Date.valueOf(LocalDate.now()));
                    ps.setTime(3, Time.valueOf(LocalTime.now()));
                    ps.setString(4, paymentMethod);
                    ps.executeUpdate();
                }
                c.commit();
                return orderId;
            } catch (SQLException | StockException e) {
                c.rollback();
                throw e;
            }
        }
    }

    public List<Order> findByUser(int userId) throws SQLException {
        return query(SELECT + "WHERE o.user_id = ? ORDER BY o.order_id DESC", userId);
    }

    public List<Order> findAll() throws SQLException {
        return query(SELECT + "ORDER BY o.order_id DESC", null);
    }

    /** Returns the order with items and payment; if userId is non-null the order must belong to that user. */
    public Order findById(int orderId, Integer userId) throws SQLException {
        String sql = SELECT + "WHERE o.order_id = ?" + (userId != null ? " AND o.user_id = ?" : "");
        try (Connection c = DBUtil.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, orderId);
            if (userId != null) ps.setInt(2, userId);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) return null;
                Order o = map(rs);
                loadDetails(c, o);
                return o;
            }
        }
    }

    public void updateStatus(int orderId, String status) throws SQLException {
        try (Connection c = DBUtil.getConnection();
             PreparedStatement ps = c.prepareStatement("UPDATE orders SET order_status = ? WHERE order_id = ?")) {
            ps.setString(1, status);
            ps.setInt(2, orderId);
            ps.executeUpdate();
        }
    }

    public void updatePaymentStatus(int orderId, String status) throws SQLException {
        try (Connection c = DBUtil.getConnection();
             PreparedStatement ps = c.prepareStatement(
                     "UPDATE payment SET payment_status = ?, payment_date = ?, payment_time = ? WHERE order_id = ?")) {
            ps.setString(1, status);
            ps.setDate(2, Date.valueOf(LocalDate.now()));
            ps.setTime(3, Time.valueOf(LocalTime.now()));
            ps.setInt(4, orderId);
            ps.executeUpdate();
        }
    }

    /** Cancels a PENDING order owned by the user and restores stock. Returns false if not cancellable. */
    public boolean cancelByCustomer(int orderId, int userId) throws SQLException {
        try (Connection c = DBUtil.getConnection()) {
            c.setAutoCommit(false);
            try {
                try (PreparedStatement ps = c.prepareStatement(
                        "UPDATE orders SET order_status = 'CANCELLED' "
                        + "WHERE order_id = ? AND user_id = ? AND order_status = 'PENDING'")) {
                    ps.setInt(1, orderId);
                    ps.setInt(2, userId);
                    if (ps.executeUpdate() == 0) {
                        c.rollback();
                        return false;
                    }
                }
                try (PreparedStatement ps = c.prepareStatement(
                        "UPDATE product p SET stock_quantity = p.stock_quantity + oi.order_quantity "
                        + "FROM order_item oi WHERE oi.order_id = ? AND oi.product_id = p.product_id")) {
                    ps.setInt(1, orderId);
                    ps.executeUpdate();
                }
                c.commit();
                return true;
            } catch (SQLException e) {
                c.rollback();
                throw e;
            }
        }
    }

    private List<Order> query(String sql, Integer userId) throws SQLException {
        List<Order> list = new ArrayList<>();
        try (Connection c = DBUtil.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            if (userId != null) ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(map(rs));
            }
        }
        return list;
    }

    private Order map(ResultSet rs) throws SQLException {
        Order o = new Order();
        o.setOrderId(rs.getInt("order_id"));
        o.setUserId(rs.getInt("user_id"));
        o.setUserName(rs.getString("user_name"));
        o.setAddressId(rs.getInt("address_id"));
        o.setDeliveryAddress(rs.getString("street") + ", " + rs.getString("postal_code") + " "
                + rs.getString("city") + ", " + rs.getString("state") + ", " + rs.getString("country"));
        o.setOrderDate(rs.getDate("order_date").toLocalDate());
        o.setOrderTime(rs.getTime("order_time").toLocalTime());
        o.setOrderStatus(rs.getString("order_status"));
        o.setTotalAmount(rs.getBigDecimal("total_amount"));
        return o;
    }

    private void loadDetails(Connection c, Order o) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(
                "SELECT oi.*, p.product_name FROM order_item oi JOIN product p ON p.product_id = oi.product_id "
                + "WHERE oi.order_id = ? ORDER BY oi.order_item_id")) {
            ps.setInt(1, o.getOrderId());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    OrderItem i = new OrderItem();
                    i.setOrderItemId(rs.getInt("order_item_id"));
                    i.setOrderId(rs.getInt("order_id"));
                    i.setProductId(rs.getInt("product_id"));
                    i.setProductName(rs.getString("product_name"));
                    i.setOrderQuantity(rs.getInt("order_quantity"));
                    i.setUnitPriceAtOrder(rs.getBigDecimal("unit_price_at_order"));
                    o.getItems().add(i);
                }
            }
        }
        try (PreparedStatement ps = c.prepareStatement("SELECT * FROM payment WHERE order_id = ?")) {
            ps.setInt(1, o.getOrderId());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Payment p = new Payment();
                    p.setPaymentId(rs.getInt("payment_id"));
                    p.setOrderId(rs.getInt("order_id"));
                    p.setPaymentDate(rs.getDate("payment_date").toLocalDate());
                    p.setPaymentTime(rs.getTime("payment_time").toLocalTime());
                    p.setPaymentMethod(rs.getString("payment_method"));
                    p.setPaymentStatus(rs.getString("payment_status"));
                    o.setPayment(p);
                }
            }
        }
    }
}
