package com.foodorder.dao;

import com.foodorder.model.Address;
import com.foodorder.util.DBUtil;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class AddressDAO {

    private Address map(ResultSet rs) throws SQLException {
        Address a = new Address();
        a.setAddressId(rs.getInt("address_id"));
        a.setUserId(rs.getInt("user_id"));
        a.setCountry(rs.getString("country"));
        a.setStreet(rs.getString("street"));
        a.setCity(rs.getString("city"));
        a.setState(rs.getString("state"));
        a.setPostalCode(rs.getString("postal_code"));
        return a;
    }

    public List<Address> findByUser(int userId) throws SQLException {
        List<Address> list = new ArrayList<>();
        try (Connection c = DBUtil.getConnection();
             PreparedStatement ps = c.prepareStatement("SELECT * FROM address WHERE user_id = ? ORDER BY address_id")) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(map(rs));
            }
        }
        return list;
    }

    /** Returns the address only if it belongs to the given user. */
    public Address findByIdForUser(int addressId, int userId) throws SQLException {
        try (Connection c = DBUtil.getConnection();
             PreparedStatement ps = c.prepareStatement("SELECT * FROM address WHERE address_id = ? AND user_id = ?")) {
            ps.setInt(1, addressId);
            ps.setInt(2, userId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? map(rs) : null;
            }
        }
    }

    public void insert(Address a) throws SQLException {
        String sql = "INSERT INTO address (user_id, country, street, city, state, postal_code) VALUES (?,?,?,?,?,?)";
        try (Connection c = DBUtil.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, a.getUserId());
            ps.setString(2, a.getCountry());
            ps.setString(3, a.getStreet());
            ps.setString(4, a.getCity());
            ps.setString(5, a.getState());
            ps.setString(6, a.getPostalCode());
            ps.executeUpdate();
        }
    }

    public void delete(int addressId, int userId) throws SQLException {
        try (Connection c = DBUtil.getConnection();
             PreparedStatement ps = c.prepareStatement("DELETE FROM address WHERE address_id = ? AND user_id = ?")) {
            ps.setInt(1, addressId);
            ps.setInt(2, userId);
            ps.executeUpdate();
        }
    }
}
