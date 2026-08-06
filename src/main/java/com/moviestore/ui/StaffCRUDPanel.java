package com.moviestore.ui;

import com.moviestore.util.UIUtils;
import com.moviestore.dao.StaffDAO;
import com.moviestore.model.Staff;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.Date;
import java.sql.SQLException;
import java.util.List;

public class StaffCRUDPanel extends JPanel {

    private final StaffDAO staffDAO = new StaffDAO();

    private JTable table;
    private DefaultTableModel tableModel;

    private JTextField idField, nameField, surnameField, hireDateField;
    private JComboBox<String> roleBox;

    // Role-specific fields, swapped via CardLayout
    private CardLayout roleCardLayout;
    private JPanel roleCardPanel;
    private JTextField cashierNumberField;
    private JTextField managerIdField, departmentField;
    private JComboBox<String> availabilityBox;

    public StaffCRUDPanel() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        tableModel = new DefaultTableModel(
                new String[]{"ID", "Name", "Surname", "Role", "Hire Date", "Extra Info"}, 0) {
            @Override
            public boolean isCellEditable(int row, int col) { return false; }
        };
        table = new JTable(tableModel);
        table.setSelectionBackground(new Color(0xA9A9A9));
        table.setSelectionForeground(Color.BLACK);
        table.setAutoCreateRowSorter(true);
        table.getSelectionModel().addListSelectionListener(e -> populateFormFromSelection());
        add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel formPanel = new JPanel(new GridLayout(2, 4, 5, 5));
        idField = new JTextField(12);
        nameField = new JTextField(12);
        surnameField = new JTextField(12);
        hireDateField = new JTextField(12); // yyyy-MM-dd

        roleBox = new JComboBox<>(new String[]{"Cashier", "Manager", "Supporter"});
        roleBox.addActionListener(e -> roleCardLayout.show(roleCardPanel, (String) roleBox.getSelectedItem()));

        formPanel.add(new JLabel("Staff ID"));
        formPanel.add(new JLabel("Name"));
        formPanel.add(new JLabel("Surname"));
        formPanel.add(new JLabel("Role"));
        formPanel.add(idField);
        formPanel.add(nameField);
        formPanel.add(surnameField);
        formPanel.add(roleBox);

        // Role-specific sub-panels
        roleCardLayout = new CardLayout();
        roleCardPanel = new JPanel(roleCardLayout);

        JPanel cashierPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        cashierNumberField = new JTextField(6);
        cashierPanel.add(new JLabel("Cashier Number:"));
        cashierPanel.add(cashierNumberField);
        roleCardPanel.add(cashierPanel, "Cashier");

        JPanel managerPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        managerIdField = new JTextField(8);
        departmentField = new JTextField(12);
        managerPanel.add(new JLabel("Manager ID:"));
        managerPanel.add(managerIdField);
        managerPanel.add(new JLabel("Department:"));
        managerPanel.add(departmentField);
        roleCardPanel.add(managerPanel, "Manager");

        JPanel supporterPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        availabilityBox = new JComboBox<>(new String[]{"true", "false"});
        supporterPanel.add(new JLabel("Available:"));
        supporterPanel.add(availabilityBox);
        roleCardPanel.add(supporterPanel, "Supporter");

        JPanel hireDatePanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        hireDatePanel.add(new JLabel("Hire Date (yyyy-MM-dd):"));
        hireDatePanel.add(hireDateField);

        JPanel buttonPanel = new JPanel();
        JButton addBtn = new JButton("Add");
        JButton updateBtn = new JButton("Update");
        JButton deleteBtn = new JButton("Delete");
        JButton clearBtn = new JButton("Clear");
        buttonPanel.add(addBtn);
        buttonPanel.add(updateBtn);
        buttonPanel.add(deleteBtn);
        buttonPanel.add(clearBtn);

        JPanel southPanel = new JPanel();
        southPanel.setLayout(new BoxLayout(southPanel, BoxLayout.Y_AXIS));
        southPanel.add(formPanel);
        southPanel.add(hireDatePanel);
        southPanel.add(roleCardPanel);
        southPanel.add(buttonPanel);
        add(southPanel, BorderLayout.SOUTH);

        addBtn.addActionListener(e -> addStaff());
        updateBtn.addActionListener(e -> updateStaff());
        deleteBtn.addActionListener(e -> deleteStaff());
        clearBtn.addActionListener(e -> clearForm());

        refreshTable();
    }

    private void refreshTable() {
        tableModel.setRowCount(0);
        try {
            List<Staff> staffList = staffDAO.getAllStaff();
            for (Staff s : staffList) {
                String extra = switch (s.getRole()) {
                    case "Cashier" -> "Cashier #" + s.getCashierNumber();
                    case "Manager" -> s.getManagerId() + " / " + s.getDepartment();
                    case "Supporter" -> "Available: " + s.getAvailability();
                    default -> "";
                };
                tableModel.addRow(new Object[]{
                        s.getStaffId(), s.getStaffName(), s.getStaffSurname(),
                        s.getRole(), s.getHireDate(), extra
                });
            }
        } catch (SQLException e) {
            showError("Failed to load staff: " + e.getMessage());
        }
    }

    private void populateFormFromSelection() {
        int row = table.getSelectedRow();
        if (row == -1) return;

        idField.setText(tableModel.getValueAt(row, 0).toString());
        nameField.setText(tableModel.getValueAt(row, 1).toString());
        surnameField.setText(tableModel.getValueAt(row, 2).toString());
        String role = tableModel.getValueAt(row, 3).toString();
        roleBox.setSelectedItem(role);
        roleCardLayout.show(roleCardPanel, role);
        Object hireDate = tableModel.getValueAt(row, 4);
        hireDateField.setText(hireDate == null ? "" : hireDate.toString());

        idField.setEditable(false);
        roleBox.setEnabled(false); // role locked once created — see DAO note
    }

    private void addStaff() {
        try {
            Staff staff = readFormAsStaff();
            staffDAO.addStaff(staff);
            UIUtils.showSuccess(this, "Staff member added successfully.");
            refreshTable();
            clearForm();
        } catch (SQLException e) {
            showError("Failed to add staff: " + e.getMessage());
        } catch (IllegalArgumentException e) {
            showError("Check that numeric/date fields are formatted correctly.");
        }
    }

    private void updateStaff() {
        if (table.getSelectedRow() == -1) {
            showError("Select a staff member in the table first.");
            return;
        }
        try {
            Staff staff = readFormAsStaff();
            staffDAO.updateStaff(staff);
            UIUtils.showSuccess(this, "Staff member updated successfully.");
            refreshTable();
            clearForm();
        } catch (SQLException e) {
            showError("Failed to update staff: " + e.getMessage());
        } catch (IllegalArgumentException e) {
            showError("Check that numeric/date fields are formatted correctly.");
        }
    }

    private void deleteStaff() {
        if (table.getSelectedRow() == -1) {
            showError("Select a staff member in the table first.");
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(this,
                "Delete staff '" + idField.getText() + "'?", "Confirm Delete",
                JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) return;

        try {
            staffDAO.deleteStaff(idField.getText());
            UIUtils.showSuccess(this, "Staff member deleted successfully.");
            refreshTable();
            clearForm();
        } catch (SQLException e) {
            showError("Failed to delete staff: " + e.getMessage());
        }
    }

    private Staff readFormAsStaff() {
        Date hireDate = hireDateField.getText().trim().isEmpty()
                ? null : Date.valueOf(hireDateField.getText().trim());

        Staff staff = new Staff(
                idField.getText().trim(),
                nameField.getText().trim(),
                surnameField.getText().trim(),
                (String) roleBox.getSelectedItem(),
                hireDate
        );

        switch (staff.getRole()) {
            case "Cashier" -> staff.setCashierNumber(Integer.parseInt(cashierNumberField.getText().trim()));
            case "Manager" -> {
                staff.setManagerId(managerIdField.getText().trim());
                staff.setDepartment(departmentField.getText().trim());
            }
            case "Supporter" -> staff.setAvailability(Boolean.parseBoolean((String) availabilityBox.getSelectedItem()));
        }
        return staff;
    }

    private void clearForm() {
        idField.setText("");
        nameField.setText("");
        surnameField.setText("");
        hireDateField.setText("");
        roleBox.setSelectedIndex(0);
        roleBox.setEnabled(true);
        cashierNumberField.setText("");
        managerIdField.setText("");
        departmentField.setText("");
        availabilityBox.setSelectedIndex(0);
        idField.setEditable(true);
        table.clearSelection();
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Error", JOptionPane.ERROR_MESSAGE);
    }
}