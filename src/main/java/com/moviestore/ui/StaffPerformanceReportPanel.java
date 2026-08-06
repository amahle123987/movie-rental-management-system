package com.moviestore.ui;

import com.moviestore.dao.ReportDAO;
import com.moviestore.model.StaffPerformanceReport;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.util.List;

public class StaffPerformanceReportPanel extends JPanel {

    private final ReportDAO reportDAO = new ReportDAO();

    private JTable table;
    private DefaultTableModel tableModel;

    public StaffPerformanceReportPanel() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JLabel titleLabel = new JLabel("Staff Performance: Rentals Handled & Revenue Generated");
        titleLabel.setFont(titleLabel.getFont().deriveFont(Font.BOLD, 16f));
        add(titleLabel, BorderLayout.NORTH);

        tableModel = new DefaultTableModel(
                new String[]{"Staff ID", "Name", "Surname", "Role", "Rentals Handled", "Total Revenue", "Avg Payment"}, 0) {
            @Override
            public boolean isCellEditable(int row, int col) { return false; }
        };
        table = new JTable(tableModel);
        table.setSelectionBackground(new Color(0xA9A9A9));
        table.setSelectionForeground(Color.BLACK);
        table.setAutoCreateRowSorter(true);
        add(new JScrollPane(table), BorderLayout.CENTER);
        table.getColumnModel().getColumn(5).setCellRenderer(new CurrencyCellRenderer());
        table.getColumnModel().getColumn(6).setCellRenderer(new CurrencyCellRenderer());

        JButton refreshBtn = new JButton("Refresh Report");
        refreshBtn.addActionListener(e -> loadReport());
        JPanel southPanel = new JPanel();
        southPanel.add(refreshBtn);
        add(southPanel, BorderLayout.SOUTH);

        loadReport();
    }

    private void loadReport() {
        tableModel.setRowCount(0);
        try {
            List<StaffPerformanceReport> results = reportDAO.getStaffPerformance();
            if (results.isEmpty()) {
                tableModel.addRow(new Object[]{"No staff found", "", "", "", "", "", ""});
                return;
            }
            for (StaffPerformanceReport r : results) {
                tableModel.addRow(new Object[]{
                        r.getStaffId(), r.getStaffName(), r.getStaffSurname(), r.getRole(),
                        r.getTotalRentalsHandled(), r.getTotalRevenue(), r.getAvgPaymentAmount()
                });
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Failed to load report: " + e.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}