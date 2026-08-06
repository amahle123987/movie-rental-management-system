package com.moviestore.dao;

import com.moviestore.model.Customer;
import com.moviestore.util.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class CustomerDAO {

    // Creates the customer AND their membership record together, atomically.
    public void addCustomer(Customer customer) throws SQLException {
        String custSql = "INSERT INTO customer_t (customer_id, customer_name, customer_surname, " +
                "customer_id_number, customer_gender, customer_email, dob) VALUES (?, ?, ?, ?, ?, ?, ?)";
        String membershipSql = "INSERT INTO membership_t (membership_id, customer_id) VALUES (?, ?)";

        try (Connection conn = DBConnection.getConnection()) {
            conn.setAutoCommit(false);
            try {
                try (PreparedStatement ps = conn.prepareStatement(custSql)) {
                    ps.setString(1, customer.getCustomerId());
                    ps.setString(2, customer.getCustomerName());
                    ps.setString(3, customer.getCustomerSurname());
                    ps.setString(4, customer.getCustomerIdNumber());
                    ps.setString(5, customer.getCustomerGender());
                    ps.setString(6, customer.getCustomerEmail());
                    ps.setDate(7, customer.getDob());
                    ps.executeUpdate();
                }

                String membershipId = "M-" + customer.getCustomerId();
                try (PreparedStatement ps = conn.prepareStatement(membershipSql)) {
                    ps.setString(1, membershipId);
                    ps.setString(2, customer.getCustomerId());
                    ps.executeUpdate();
                }

                conn.commit();
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        }
    }

    public void updateCustomer(Customer customer) throws SQLException {
        String sql = "UPDATE customer_t SET customer_name = ?, customer_surname = ?, customer_id_number = ?, " +
                "customer_gender = ?, customer_email = ?, dob = ? WHERE customer_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, customer.getCustomerName());
            ps.setString(2, customer.getCustomerSurname());
            ps.setString(3, customer.getCustomerIdNumber());
            ps.setString(4, customer.getCustomerGender());
            ps.setString(5, customer.getCustomerEmail());
            ps.setDate(6, customer.getDob());
            ps.setString(7, customer.getCustomerId());
            ps.executeUpdate();
        }
    }

    // membership_t has ON DELETE CASCADE on customer_id, so deleting the
    // customer automatically removes their membership record too.
    public void deleteCustomer(String customerId) throws SQLException {
        String sql = "DELETE FROM customer_t WHERE customer_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, customerId);
            ps.executeUpdate();
        }
    }

    public List<Customer> getAllCustomers() throws SQLException {
        List<Customer> customers = new ArrayList<>();
        String sql = "SELECT * FROM customer_t";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                customers.add(new Customer(
                    rs.getString("customer_id"),
                    rs.getString("customer_name"),
                    rs.getString("customer_surname"),
                    rs.getString("customer_id_number"),
                    rs.getString("customer_gender"),
                    rs.getString("customer_email"),
                    rs.getDate("dob")
                ));
            }
        }
        return customers;
    }
}
