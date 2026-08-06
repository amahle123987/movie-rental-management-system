package com.moviestore.dao;

import com.moviestore.model.Staff;
import com.moviestore.util.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class StaffDAO {

    // Inserts into staff_t, then the matching subtype table, atomically.
    public void addStaff(Staff staff) throws SQLException {
        String staffSql = "INSERT INTO staff_t (staff_id, staff_name, staff_surname, role, hire_date) " +
                "VALUES (?, ?, ?, ?, ?)";

        try (Connection conn = DBConnection.getConnection()) {
            conn.setAutoCommit(false);
            try {
                try (PreparedStatement ps = conn.prepareStatement(staffSql)) {
                    ps.setString(1, staff.getStaffId());
                    ps.setString(2, staff.getStaffName());
                    ps.setString(3, staff.getStaffSurname());
                    ps.setString(4, staff.getRole());
                    ps.setDate(5, staff.getHireDate());
                    ps.executeUpdate();
                }

                insertSubtype(conn, staff);
                conn.commit();
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        }
    }

    private void insertSubtype(Connection conn, Staff staff) throws SQLException {
        switch (staff.getRole()) {
            case "Cashier" -> {
                String sql = "INSERT INTO cashier_t (staff_id, cashier_number) VALUES (?, ?)";
                try (PreparedStatement ps = conn.prepareStatement(sql)) {
                    ps.setString(1, staff.getStaffId());
                    ps.setInt(2, staff.getCashierNumber());
                    ps.executeUpdate();
                }
            }
            case "Manager" -> {
                String sql = "INSERT INTO manager_t (staff_id, manager_id, department) VALUES (?, ?, ?)";
                try (PreparedStatement ps = conn.prepareStatement(sql)) {
                    ps.setString(1, staff.getStaffId());
                    ps.setString(2, staff.getManagerId());
                    ps.setString(3, staff.getDepartment());
                    ps.executeUpdate();
                }
            }
            case "Supporter" -> {
                String sql = "INSERT INTO supporter_t (staff_id, avaliability) VALUES (?, ?)";
                try (PreparedStatement ps = conn.prepareStatement(sql)) {
                    ps.setString(1, staff.getStaffId());
                    ps.setBoolean(2, staff.getAvailability());
                    ps.executeUpdate();
                }
            }
            default -> throw new SQLException("Unknown role: " + staff.getRole());
        }
    }

    // Updates common fields in staff_t, then the subtype-specific fields.
    // Role itself is not editable once set — changing it would mean moving
    // the row between subtype tables, which this simple version doesn't support.
    public void updateStaff(Staff staff) throws SQLException {
        String staffSql = "UPDATE staff_t SET staff_name = ?, staff_surname = ?, hire_date = ? WHERE staff_id = ?";

        try (Connection conn = DBConnection.getConnection()) {
            conn.setAutoCommit(false);
            try {
                try (PreparedStatement ps = conn.prepareStatement(staffSql)) {
                    ps.setString(1, staff.getStaffName());
                    ps.setString(2, staff.getStaffSurname());
                    ps.setDate(3, staff.getHireDate());
                    ps.setString(4, staff.getStaffId());
                    ps.executeUpdate();
                }

                updateSubtype(conn, staff);
                conn.commit();
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        }
    }

    private void updateSubtype(Connection conn, Staff staff) throws SQLException {
        switch (staff.getRole()) {
            case "Cashier" -> {
                String sql = "UPDATE cashier_t SET cashier_number = ? WHERE staff_id = ?";
                try (PreparedStatement ps = conn.prepareStatement(sql)) {
                    ps.setInt(1, staff.getCashierNumber());
                    ps.setString(2, staff.getStaffId());
                    ps.executeUpdate();
                }
            }
            case "Manager" -> {
                String sql = "UPDATE manager_t SET manager_id = ?, department = ? WHERE staff_id = ?";
                try (PreparedStatement ps = conn.prepareStatement(sql)) {
                    ps.setString(1, staff.getManagerId());
                    ps.setString(2, staff.getDepartment());
                    ps.setString(3, staff.getStaffId());
                    ps.executeUpdate();
                }
            }
            case "Supporter" -> {
                String sql = "UPDATE supporter_t SET avaliability = ? WHERE staff_id = ?";
                try (PreparedStatement ps = conn.prepareStatement(sql)) {
                    ps.setBoolean(1, staff.getAvailability());
                    ps.setString(2, staff.getStaffId());
                    ps.executeUpdate();
                }
            }
            default -> throw new SQLException("Unknown role: " + staff.getRole());
        }
    }

    // Subtype tables have ON DELETE CASCADE on staff_id, so this alone
    // removes the matching cashier_t/manager_t/supporter_t row too.
    public void deleteStaff(String staffId) throws SQLException {
        String sql = "DELETE FROM staff_t WHERE staff_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, staffId);
            ps.executeUpdate();
        }
    }

    // Single query pulling staff_t plus all three subtype tables via LEFT JOIN —
    // only the columns matching that staff member's actual role will be non-null.
    public List<Staff> getAllStaff() throws SQLException {
        List<Staff> staffList = new ArrayList<>();
        String sql = "SELECT s.staff_id, s.staff_name, s.staff_surname, s.role, s.hire_date, " +
                "c.cashier_number, m.manager_id, m.department, sp.avaliability " +
                "FROM staff_t s " +
                "LEFT JOIN cashier_t c ON s.staff_id = c.staff_id " +
                "LEFT JOIN manager_t m ON s.staff_id = m.staff_id " +
                "LEFT JOIN supporter_t sp ON s.staff_id = sp.staff_id";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Staff staff = new Staff(
                        rs.getString("staff_id"),
                        rs.getString("staff_name"),
                        rs.getString("staff_surname"),
                        rs.getString("role"),
                        rs.getDate("hire_date")
                );
                int cashierNum = rs.getInt("cashier_number");
                if (!rs.wasNull()) staff.setCashierNumber(cashierNum);

                staff.setManagerId(rs.getString("manager_id"));
                staff.setDepartment(rs.getString("department"));

                boolean avail = rs.getBoolean("avaliability");
                if (!rs.wasNull()) staff.setAvailability(avail);

                staffList.add(staff);
            }
        }
        return staffList;
    }
}
