package com.moviestore.ui;

import com.moviestore.util.UIUtils;
import com.moviestore.dao.OrderRentalDAO;
import com.moviestore.model.OrderRental;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.math.BigDecimal;
import java.sql.Date;
import java.sql.SQLException;
import java.util.List;

public class OrderRentalCRUDPanel extends JPanel {

    private final OrderRentalDAO orderRentalDAO = new OrderRentalDAO();

    private JTable table;
    private DefaultTableModel tableModel;

    private JTextField orderIdField, titleField, membershipIdField, quantityField,
            priceField, rentalIdField, dueDateField, staffIdField;
    private JComboBox<String> orderStatusBox, rentalStatusBox;

    public OrderRentalCRUDPanel() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        tableModel = new DefaultTableModel(new String[]{
                "Order ID", "Date", "Title", "Membership ID", "Qty", "Price",
                "Order Status", "Rental ID", "Due Date", "Rental Status", "Staff ID"}, 0) {
            @Override
            public boolean isCellEditable(int row, int col) { return false; }
        };
        table = new JTable(tableModel);
        table.setSelectionBackground(new Color(0xA9A9A9));
        table.setSelectionForeground(Color.BLACK);
        table.setAutoCreateRowSorter(true);
        table.getSelectionModel().addListSelectionListener(e -> populateFormFromSelection());
        add(new JScrollPane(table), BorderLayout.CENTER);
        table.getColumnModel().getColumn(5).setCellRenderer(new CurrencyCellRenderer());

        JPanel formPanel = new JPanel(new GridLayout(2, 5, 5, 5));
        orderIdField = new JTextField(10);
        titleField = new JTextField(15);
        membershipIdField = new JTextField(10);
        quantityField = new JTextField(5);
        priceField = new JTextField(8);
        rentalIdField = new JTextField(6);
        staffIdField = new JTextField(8);

        formPanel.add(new JLabel("Order ID"));
        formPanel.add(new JLabel("Movie Title"));
        formPanel.add(new JLabel("Membership ID"));
        formPanel.add(new JLabel("Quantity"));
        formPanel.add(new JLabel("Price"));
        formPanel.add(orderIdField);
        formPanel.add(titleField);
        formPanel.add(membershipIdField);
        formPanel.add(quantityField);
        formPanel.add(priceField);

        JPanel rentalPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        rentalPanel.add(new JLabel("Rental ID:"));
        rentalPanel.add(rentalIdField);
        rentalPanel.add(new JLabel("Staff ID:"));
        rentalPanel.add(staffIdField);

        dueDateField = new JTextField(10); // yyyy-MM-dd, only used on Update
        orderStatusBox = new JComboBox<>(new String[]{"Pending", "Completed", "Cancelled"});
        rentalStatusBox = new JComboBox<>(new String[]{"Active", "Returned", "Overdue"});

        JPanel statusPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        statusPanel.add(new JLabel("Order Status:"));
        statusPanel.add(orderStatusBox);
        statusPanel.add(new JLabel("Rental Status:"));
        statusPanel.add(rentalStatusBox);
        statusPanel.add(new JLabel("Due Date (yyyy-MM-dd):"));
        statusPanel.add(dueDateField);

        JPanel buttonPanel = new JPanel();
        JButton addBtn = new JButton("Add (New Rental)");
        JButton updateBtn = new JButton("Update Status");
        JButton deleteBtn = new JButton("Delete");
        JButton clearBtn = new JButton("Clear");
        buttonPanel.add(addBtn);
        buttonPanel.add(updateBtn);
        buttonPanel.add(deleteBtn);
        buttonPanel.add(clearBtn);

        JPanel southPanel = new JPanel();
        southPanel.setLayout(new BoxLayout(southPanel, BoxLayout.Y_AXIS));
        southPanel.add(formPanel);
        southPanel.add(rentalPanel);
        southPanel.add(statusPanel);
        southPanel.add(buttonPanel);
        add(southPanel, BorderLayout.SOUTH);

        addBtn.addActionListener(e -> addOrderRental());
        updateBtn.addActionListener(e -> updateOrderRental());
        deleteBtn.addActionListener(e -> deleteOrderRental());
        clearBtn.addActionListener(e -> clearForm());

        refreshTable();
    }

    private void refreshTable() {
        tableModel.setRowCount(0);
        try {
            List<OrderRental> list = orderRentalDAO.getAllOrderRentals();
            for (OrderRental or : list) {
                tableModel.addRow(new Object[]{
                        or.getOrderId(), or.getDateOfOrder(), or.getTitle(), or.getMembershipId(),
                        or.getQuantity(), or.getPrice(), or.getOrderStatus(),
                        or.getRentalId(), or.getDueDate(), or.getRentalStatus(), or.getStaffId()
                });
            }
        } catch (SQLException e) {
            showError("Failed to load orders/rentals: " + e.getMessage());
        }
    }

    private void populateFormFromSelection() {
        int row = table.getSelectedRow();
        if (row == -1) return;

        orderIdField.setText(tableModel.getValueAt(row, 0).toString());
        titleField.setText(tableModel.getValueAt(row, 2).toString());
        membershipIdField.setText(tableModel.getValueAt(row, 3).toString());
        quantityField.setText(tableModel.getValueAt(row, 4).toString());
        priceField.setText(tableModel.getValueAt(row, 5).toString());
        orderStatusBox.setSelectedItem(tableModel.getValueAt(row, 6).toString());
        rentalIdField.setText(tableModel.getValueAt(row, 7).toString());
        Object due = tableModel.getValueAt(row, 8);
        dueDateField.setText(due == null ? "" : due.toString());
        rentalStatusBox.setSelectedItem(tableModel.getValueAt(row, 9).toString());
        Object staff = tableModel.getValueAt(row, 10);
        staffIdField.setText(staff == null ? "" : staff.toString());

        orderIdField.setEditable(false);
        rentalIdField.setEditable(false);
    }

    private void addOrderRental() {
        try {
            OrderRental or = new OrderRental(
                    orderIdField.getText().trim(), null,
                    titleField.getText().trim(), membershipIdField.getText().trim(),
                    Integer.parseInt(quantityField.getText().trim()),
                    new BigDecimal(priceField.getText().trim()),
                    null, rentalIdField.getText().trim(), null, null,
                    staffIdField.getText().trim()
            );
            orderRentalDAO.addOrderRental(or);
            UIUtils.showSuccess(this, "Order rental added successfully.");
            refreshTable();
            clearForm();
        } catch (SQLException e) {
            showError("Failed to process rental: " + e.getMessage());
        } catch (NumberFormatException e) {
            showError("Quantity and Price must be valid numbers.");
        }
    }

    private void updateOrderRental() {
        if (table.getSelectedRow() == -1) {
            showError("Select a row in the table first.");
            return;
        }
        try {
            Date due = dueDateField.getText().trim().isEmpty()
                    ? null : Date.valueOf(dueDateField.getText().trim());
            OrderRental or = new OrderRental(
                    orderIdField.getText().trim(), null, titleField.getText().trim(),
                    membershipIdField.getText().trim(), Integer.parseInt(quantityField.getText().trim()),
                    new BigDecimal(priceField.getText().trim()),
                    (String) orderStatusBox.getSelectedItem(),
                    rentalIdField.getText().trim(), due,
                    (String) rentalStatusBox.getSelectedItem(),
                    staffIdField.getText().trim()
            );
            orderRentalDAO.updateOrderRental(or);
            UIUtils.showSuccess(this, "Order rental updated successfully.");
            refreshTable();
            clearForm();
        } catch (SQLException e) {
            showError("Failed to update: " + e.getMessage());
        } catch (IllegalArgumentException e) {
            showError("Check that numeric/date fields are formatted correctly.");
        }
    }

    private void deleteOrderRental() {
        if (table.getSelectedRow() == -1) {
            showError("Select a row in the table first.");
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(this,
                "Delete order '" + orderIdField.getText() + "'? This also removes its rental, payment, and fine records.",
                "Confirm Delete", JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) return;

        try {
            orderRentalDAO.deleteOrderRental(orderIdField.getText());
            UIUtils.showSuccess(this, "Order rental deleted successfully.");
            refreshTable();
            clearForm();
        } catch (SQLException e) {
            showError("Failed to delete: " + e.getMessage());
        }
    }

    private void clearForm() {
        orderIdField.setText("");
        titleField.setText("");
        membershipIdField.setText("");
        quantityField.setText("");
        priceField.setText("");
        rentalIdField.setText("");
        dueDateField.setText("");
        staffIdField.setText("");
        orderStatusBox.setSelectedIndex(0);
        rentalStatusBox.setSelectedIndex(0);
        orderIdField.setEditable(true);
        rentalIdField.setEditable(true);
        table.clearSelection();
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Error", JOptionPane.ERROR_MESSAGE);
    }
}