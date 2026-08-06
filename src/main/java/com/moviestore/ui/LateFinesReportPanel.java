package com.moviestore.ui;

import com.moviestore.dao.ReportDAO;
import com.moviestore.model.LateFineReport;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.util.List;

public class LateFinesReportPanel extends JPanel {

    private final ReportDAO reportDAO = new ReportDAO();

    private JTable table;
    private DefaultTableModel tableModel;

    public LateFinesReportPanel() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JLabel titleLabel = new JLabel("Movies Generating the Most Late-Return Fines");
        titleLabel.setFont(titleLabel.getFont().deriveFont(Font.BOLD, 16f));
        add(titleLabel, BorderLayout.NORTH);

        tableModel = new DefaultTableModel(
                new String[]{"Movie Title", "Total Late Fines", "Total Fine Amount", "Avg Days Overdue"}, 0) {
            @Override
            public boolean isCellEditable(int row, int col) { return false; }
        };
        table = new JTable(tableModel);
        table.setSelectionBackground(new Color(0xA9A9A9));
        table.setSelectionForeground(Color.BLACK);
        table.setAutoCreateRowSorter(true);
        add(new JScrollPane(table), BorderLayout.CENTER);
        table.getColumnModel().getColumn(2).setCellRenderer(new CurrencyCellRenderer());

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
            List<LateFineReport> results = reportDAO.getMoviesWithMostLateFines();
            if (results.isEmpty()) {
                tableModel.addRow(new Object[]{"No late fines recorded", "", "", ""});
                return;
            }
            for (LateFineReport r : results) {
                tableModel.addRow(new Object[]{
                        r.getTitle(), r.getTotalLateFines(), r.getTotalFineAmount(),
                        String.format("%.1f", r.getAvgDaysOverdue())
                });
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Failed to load report: " + e.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}