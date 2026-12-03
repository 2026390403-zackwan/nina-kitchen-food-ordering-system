package com.foodorder.dao;

import com.foodorder.model.Product;
import com.foodorder.util.DBUtil;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ProductDAO {

    private static final String SELECT =
            "SELECT p.*, c.category_name FROM product p JOIN category c ON c.category_id = p.category_id ";

    private Product map(ResultSet rs) throws SQLException {
        Product p = new Product();
        p.setProductId(rs.getInt("product_id"));
        p.setCategoryId(rs.getInt("category_id"));
        p.setCategoryName(rs.getString("category_name"));
        p.setProductName(rs.getString("product_name"));
        p.setProductDescription(rs.getString("product_description"));
        p.setStockQuantity(rs.getInt("stock_quantity"));
        p.setAvailabilityStatus(rs.getString("availability_status"));
        p.setCurrentUnitPrice(rs.getBigDecimal("current_unit_price"));
        return p;
    }

    /** categoryId <= 0 means all categories; onlyAvailable hides unavailable / out-of-stock items. */
    public List<Product> findAll(int categoryId, boolean onlyAvailable) throws SQLException {
        StringBuilder sql = new StringBuilder(SELECT).append("WHERE 1=1 ");
        if (categoryId > 0) sql.append("AND p.category_id = ? ");
        if (onlyAvailable) sql.append("AND p.availability_status = 'AVAILABLE' AND p.stock_quantity > 0 ");
        sql.append("ORDER BY c.category_name, p.product_name");
        List<Product> list = new ArrayList<>();
        try (Connection c = DBUtil.getConnection(); PreparedStatement ps = c.prepareStatement(sql.toString())) {
            if (categoryId > 0) ps.setInt(1, categoryId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(map(rs));
            }
        }
        return list;
    }

    public Product findById(int id) throws SQLException {
        try (Connection c = DBUtil.getConnection();
             PreparedStatement ps = c.prepareStatement(SELECT + "WHERE p.product_id = ?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? map(rs) : null;
            }
        }
    }

    public void insert(Product p) throws SQLException {
        String sql = "INSERT INTO product (category_id, product_name, product_description, stock_quantity, "
                + "availability_status, current_unit_price) VALUES (?,?,?,?,?,?)";
        try (Connection c = DBUtil.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            bind(ps, p);
            ps.executeUpdate();
        }
    }

    public void update(Product p) throws SQLException {
        String sql = "UPDATE product SET category_id=?, product_name=?, product_description=?, stock_quantity=?, "
                + "availability_status=?, current_unit_price=? WHERE product_id=?";
        try (Connection c = DBUtil.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            bind(ps, p);
            ps.setInt(7, p.getProductId());
            ps.executeUpdate();
        }
    }

    private void bind(PreparedStatement ps, Product p) throws SQLException {
        ps.setInt(1, p.getCategoryId());
        ps.setString(2, p.getProductName());
        ps.setString(3, p.getProductDescription());
        ps.setInt(4, p.getStockQuantity());
        ps.setString(5, p.getAvailabilityStatus());
        ps.setBigDecimal(6, p.getCurrentUnitPrice());
    }

    /** Fails with an FK violation if the product appears in past orders; mark it UNAVAILABLE instead. */
    public void delete(int id) throws SQLException {
        try (Connection c = DBUtil.getConnection();
             PreparedStatement ps = c.prepareStatement("DELETE FROM product WHERE product_id = ?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }
}
