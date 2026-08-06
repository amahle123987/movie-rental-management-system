package com.moviestore.ui;

import com.moviestore.dao.ReportDAO;
import com.moviestore.model.TopCustomerReport;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.util.List;

public class TopCustomersReportPanel extends JPanel {

    private final ReportDAO reportDAO = new ReportDAO();

    private JTable table;
    private DefaultTableModel tableModel;

    public TopCustomersReportPanel() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JLabel titleLabel = new JLabel("Top Customers by Total Spend (Completed Payments Only)");
        titleLabel.setFont(titleLabel.getFont().deriveFont(Font.BOLD, 16f));
        add(titleLabel, BorderLayout.NORTH);

        tableModel = new DefaultTableModel(
                new String[]{"Customer ID", "Name", "Surname", "Total Orders", "Total Spent"}, 0) {
            @Override
            public boolean isCellEditable(int row, int col) { return false; }
        };
        table = new JTable(tableModel);
        table.setSelectionBackground(new Color(0xA9A9A9));
        table.setSelectionForeground(Color.BLACK);
        table.setAutoCreateRowSorter(true);
        add(new JScrollPane(table), BorderLayout.CENTER);
        table.getColumnModel().getColumn(4).setCellRenderer(new CurrencyCellRenderer());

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
            List<TopCustomerReport> results = reportDAO.getTopCustomersBySpend();
            if (results.isEmpty()) {
                tableModel.addRow(new Object[]{"—", "No completed payments found", "", "", ""});
                return;
            }
            for (TopCustomerReport r : results) {
                tableModel.addRow(new Object[]{
                        r.getCustomerId(), r.getCustomerName(), r.getCustomerSurname(),
                        r.getTotalOrders(), r.getTotalSpent()
                });
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Failed to load report: " + e.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
