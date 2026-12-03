package com.foodorder.dao;

import com.foodorder.model.User;
import com.foodorder.util.DBUtil;
import java.sql.*;

public class UserDAO {

    private User map(ResultSet rs) throws SQLException {
        User u = new User();
        u.setUserId(rs.getInt("user_id"));
        u.setUserEmail(rs.getString("user_email"));
        u.setUserName(rs.getString("user_name"));
        u.setUserPhone(rs.getString("user_phone"));
        u.setUserRole(rs.getString("user_role"));
        u.setPasswordHash(rs.getString("password_hash"));
        return u;
    }

    public User findByEmail(String email) throws SQLException {
        String sql = "SELECT * FROM users WHERE LOWER(user_email) = LOWER(?)";
        try (Connection c = DBUtil.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, email);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? map(rs) : null;
            }
        }
    }

    public int insert(User u) throws SQLException {
        String sql = "INSERT INTO users (user_email, user_name, user_phone, user_role, password_hash) "
                + "VALUES (?,?,?,?,?) RETURNING user_id";
        try (Connection c = DBUtil.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, u.getUserEmail());
            ps.setString(2, u.getUserName());
            ps.setString(3, u.getUserPhone());
            ps.setString(4, u.getUserRole() == null ? "CUSTOMER" : u.getUserRole());
            ps.setString(5, u.getPasswordHash());
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1);
            }
        }
    }
}
