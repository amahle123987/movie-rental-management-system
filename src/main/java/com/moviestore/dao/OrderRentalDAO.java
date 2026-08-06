package com.moviestore.dao;

import com.moviestore.model.OrderRental;
import com.moviestore.util.DBConnection;

import java.math.BigDecimal;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class OrderRentalDAO {

    // Calls the new_rental stored procedure — it inserts into order_t AND
    // rental_t together, including the handling staff member, so we don't
    // do raw INSERTs here at all.
    public void addOrderRental(OrderRental or) throws SQLException {
        String sql = "{call new_rental(?, ?, ?, ?, ?, ?, ?)}";
        try (Connection conn = DBConnection.getConnection();
             CallableStatement cs = conn.prepareCall(sql)) {
            cs.setString(1, or.getOrderId());
            cs.setString(2, or.getTitle());
            cs.setString(3, or.getMembershipId());
            cs.setInt(4, or.getQuantity());
            cs.setBigDecimal(5, or.getPrice());
            cs.setString(6, or.getRentalId());
            cs.setString(7, or.getStaffId());
            cs.execute();
        }
    }

    // order_status and rental_status live in different tables, so this
    // updates both, atomically.
    public void updateOrderRental(OrderRental or) throws SQLException {
        String orderSql = "UPDATE order_t SET order_status = ? WHERE order_id = ?";
        String rentalSql = "UPDATE rental_t SET rental_status = ?, due_date = ?, staff_id = ? WHERE rental_id = ?";

        try (Connection conn = DBConnection.getConnection()) {
            conn.setAutoCommit(false);
            try {
                try (PreparedStatement ps = conn.prepareStatement(orderSql)) {
                    ps.setString(1, or.getOrderStatus());
                    ps.setString(2, or.getOrderId());
                    ps.executeUpdate();
                }
                try (PreparedStatement ps = conn.prepareStatement(rentalSql)) {
                    ps.setString(1, or.getRentalStatus());
                    ps.setDate(2, or.getDueDate());
                    ps.setString(3, or.getStaffId());
                    ps.setString(4, or.getRentalId());
                    ps.executeUpdate();
                }
                conn.commit();
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        }
    }

    // rental_t (and everything hanging off it — payment_t, fine_t, return_t)
    // all cascade from order_t via ON DELETE CASCADE, so deleting the order
    // is enough.
    public void deleteOrderRental(String orderId) throws SQLException {
        String sql = "DELETE FROM order_t WHERE order_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, orderId);
            ps.executeUpdate();
        }
    }

    public List<OrderRental> getAllOrderRentals() throws SQLException {
        List<OrderRental> list = new ArrayList<>();
        String sql = "SELECT o.order_id, o.date_of_order, o.title, o.membership_id, o.quantity, " +
                "o.price, o.order_status, r.rental_id, r.due_date, r.rental_status, r.staff_id " +
                "FROM order_t o JOIN rental_t r ON o.order_id = r.order_id";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(new OrderRental(
                        rs.getString("order_id"),
                        rs.getDate("date_of_order"),
                        rs.getString("title"),
                        rs.getString("membership_id"),
                        rs.getInt("quantity"),
                        rs.getBigDecimal("price"),
                        rs.getString("order_status"),
                        rs.getString("rental_id"),
                        rs.getDate("due_date"),
                        rs.getString("rental_status"),
                        rs.getString("staff_id")
                ));
            }
        }
        return list;
    }
}