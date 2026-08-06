package com.moviestore.dao;

import com.moviestore.model.Format;
import com.moviestore.util.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class FormatDAO {

    public void addFormat(Format format) throws SQLException {
        String sql = "INSERT INTO format_t (format_id, format_type, avaliability_status, title) VALUES (?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, format.getFormatId());
            ps.setString(2, format.getFormatType());
            ps.setBoolean(3, format.isAvailabilityStatus());
            ps.setString(4, format.getTitle());
            ps.executeUpdate();
        }
    }

    public void updateFormat(Format format) throws SQLException {
        String sql = "UPDATE format_t SET format_type = ?, avaliability_status = ?, title = ? WHERE format_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, format.getFormatType());
            ps.setBoolean(2, format.isAvailabilityStatus());
            ps.setString(3, format.getTitle());
            ps.setString(4, format.getFormatId());
            ps.executeUpdate();
        }
    }

    public void deleteFormat(String formatId) throws SQLException {
        String sql = "DELETE FROM format_t WHERE format_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, formatId);
            ps.executeUpdate();
        }
    }

    public List<Format> getAllFormats() throws SQLException {
        List<Format> formats = new ArrayList<>();
        String sql = "SELECT * FROM format_t";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                formats.add(new Format(
                    rs.getString("format_id"),
                    rs.getString("format_type"),
                    rs.getBoolean("avaliability_status"),
                    rs.getString("title")
                ));
            }
        }
        return formats;
    }
}