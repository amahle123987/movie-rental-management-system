package com.moviestore.dao;

import java.math.BigDecimal;
import com.moviestore.model.StaffPerformanceReport;
import com.moviestore.model.LateFineReport;
import com.moviestore.model.TopCustomerReport;
import com.moviestore.util.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ReportDAO {
	
	
	// Report 3: Staff performance — rentals handled and revenue generated,
	// joining staff -> rental -> payment -> order (4 tables).
	// LEFT JOINs so staff with zero rentals still appear, with 0/null stats.
	public List<StaffPerformanceReport> getStaffPerformance() throws SQLException {
	    List<StaffPerformanceReport> results = new ArrayList<>();
	    String sql = "SELECT s.staff_id, s.staff_name, s.staff_surname, s.role, " +
	            "COUNT(DISTINCT r.rental_id) AS total_rentals, " +
	            "SUM(CASE WHEN p.payment_status = 'Completed' THEN p.amount ELSE 0 END) AS total_revenue, " +
	            "AVG(CASE WHEN p.payment_status = 'Completed' THEN p.amount END) AS avg_payment " +
	            "FROM staff_t s " +
	            "LEFT JOIN rental_t r ON s.staff_id = r.staff_id " +
	            "LEFT JOIN payment_t p ON r.rental_id = p.rental_id " +
	            "LEFT JOIN order_t o ON r.order_id = o.order_id " +
	            "GROUP BY s.staff_id, s.staff_name, s.staff_surname, s.role " +
	            "ORDER BY total_revenue DESC";

	    try (Connection conn = DBConnection.getConnection();
	         PreparedStatement ps = conn.prepareStatement(sql);
	         ResultSet rs = ps.executeQuery()) {
	        while (rs.next()) {
	            BigDecimal avg = rs.getBigDecimal("avg_payment");
	            results.add(new StaffPerformanceReport(
	                    rs.getString("staff_id"),
	                    rs.getString("staff_name"),
	                    rs.getString("staff_surname"),
	                    rs.getString("role"),
	                    rs.getInt("total_rentals"),
	                    rs.getBigDecimal("total_revenue"),
	                    avg == null ? BigDecimal.ZERO : avg
	            ));
	        }
	    }
	    return results;
	}
	
	
	// Report 2: Which movies generate the most late-return fines,
	// joining movie -> rental -> fine -> late_return_fee (4 tables).
	public List<LateFineReport> getMoviesWithMostLateFines() throws SQLException {
	    List<LateFineReport> results = new ArrayList<>();
	    String sql = "SELECT m.title, COUNT(f.fine_id) AS total_late_fines, " +
	            "SUM(f.amount) AS total_fine_amount, AVG(lrf.days_overdue) AS avg_days_overdue " +
	            "FROM movie_t m " +
	            "JOIN rental_t r ON m.title = r.title " +
	            "JOIN fine_t f ON r.rental_id = f.rental_id " +
	            "JOIN late_return_fee_t lrf ON f.fine_id = lrf.fine_id " +
	            "GROUP BY m.title " +
	            "ORDER BY total_fine_amount DESC";

	    try (Connection conn = DBConnection.getConnection();
	         PreparedStatement ps = conn.prepareStatement(sql);
	         ResultSet rs = ps.executeQuery()) {
	        while (rs.next()) {
	            results.add(new LateFineReport(
	                    rs.getString("title"),
	                    rs.getInt("total_late_fines"),
	                    rs.getBigDecimal("total_fine_amount"),
	                    rs.getDouble("avg_days_overdue")
	            ));
	        }
	    }
	    return results;
	}

    // Report 1: Which customers have spent the most (completed payments only),
    // joining customer -> membership -> order -> rental -> payment (5 tables).
    public List<TopCustomerReport> getTopCustomersBySpend() throws SQLException {
        List<TopCustomerReport> results = new ArrayList<>();
        String sql = "SELECT c.customer_id, c.customer_name, c.customer_surname, " +
                "COUNT(DISTINCT o.order_id) AS total_orders, SUM(p.amount) AS total_spent " +
                "FROM customer_t c " +
                "JOIN membership_t m ON c.customer_id = m.customer_id " +
                "JOIN order_t o ON m.membership_id = o.membership_id " +
                "JOIN rental_t r ON o.order_id = r.order_id " +
                "JOIN payment_t p ON r.rental_id = p.rental_id " +
                "WHERE p.payment_status = 'Completed' " +
                "GROUP BY c.customer_id, c.customer_name, c.customer_surname " +
                "ORDER BY total_spent DESC";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                results.add(new TopCustomerReport(
                        rs.getString("customer_id"),
                        rs.getString("customer_name"),
                        rs.getString("customer_surname"),
                        rs.getInt("total_orders"),
                        rs.getBigDecimal("total_spent")
                ));
            }
        }
        return results;
    } 
    
}
