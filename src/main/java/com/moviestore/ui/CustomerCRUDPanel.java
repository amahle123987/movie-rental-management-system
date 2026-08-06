package com.moviestore.ui;

import com.moviestore.util.UIUtils;
import com.moviestore.dao.CustomerDAO;
import com.moviestore.model.Customer;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.Date;
import java.sql.SQLException;
import java.util.List;

public class CustomerCRUDPanel extends JPanel {

    private final CustomerDAO customerDAO = new CustomerDAO();

    private JTable table;
    private DefaultTableModel tableModel;

    private JTextField idField, nameField, surnameField, idNumberField, emailField, dobField;
    private JComboBox<String> genderBox;

    public CustomerCRUDPanel() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        tableModel = new DefaultTableModel(
                new String[]{"ID", "Name", "Surname", "ID Number", "Gender", "Email", "DOB"}, 0) {
            @Override
            public boolean isCellEditable(int row, int col) { return false; }
        };
        table = new JTable(tableModel);
        table.setSelectionBackground(new Color(0xA9A9A9));
        table.setSelectionForeground(Color.BLACK);
        table.setAutoCreateRowSorter(true);
        table.getSelectionModel().addListSelectionListener(e -> populateFormFromSelection());
        add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel formPanel = new JPanel(new GridLayout(2, 6, 5, 5));
        idField = new JTextField();
        nameField = new JTextField();
        surnameField = new JTextField();
        idNumberField = new JTextField();
        genderBox = new JComboBox<>(new String[]{"Male", "Female"});
        emailField = new JTextField();
        dobField = new JTextField(10); // format: yyyy-MM-dd

        formPanel.add(new JLabel("Customer ID"));
        formPanel.add(new JLabel("Name"));
        formPanel.add(new JLabel("Surname"));
        formPanel.add(new JLabel("ID Number"));
        formPanel.add(new JLabel("Gender"));
        formPanel.add(new JLabel("Email"));
        formPanel.add(idField);
        formPanel.add(nameField);
        formPanel.add(surnameField);
        formPanel.add(idNumberField);
        formPanel.add(genderBox);
        formPanel.add(emailField);

        JPanel dobPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        dobPanel.add(new JLabel("DOB (yyyy-MM-dd):"));
        dobPanel.add(dobField);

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
        southPanel.add(dobPanel);
        southPanel.add(buttonPanel);
        add(southPanel, BorderLayout.SOUTH);

        addBtn.addActionListener(e -> addCustomer());
        updateBtn.addActionListener(e -> updateCustomer());
        deleteBtn.addActionListener(e -> deleteCustomer());
        clearBtn.addActionListener(e -> clearForm());

        refreshTable();
    }

    private void refreshTable() {
        tableModel.setRowCount(0);
        try {
            List<Customer> customers = customerDAO.getAllCustomers();
            for (Customer c : customers) {
                tableModel.addRow(new Object[]{
                        c.getCustomerId(), c.getCustomerName(), c.getCustomerSurname(),
                        c.getCustomerIdNumber(), c.getCustomerGender(), c.getCustomerEmail(), c.getDob()
                });
            }
        } catch (SQLException e) {
            showError("Failed to load customers: " + e.getMessage());
        }
    }

    private void populateFormFromSelection() {
        int row = table.getSelectedRow();
        if (row == -1) return;
        idField.setText(tableModel.getValueAt(row, 0).toString());
        nameField.setText(tableModel.getValueAt(row, 1).toString());
        surnameField.setText(tableModel.getValueAt(row, 2).toString());
        idNumberField.setText(tableModel.getValueAt(row, 3).toString());
        genderBox.setSelectedItem(tableModel.getValueAt(row, 4).toString());
        emailField.setText(tableModel.getValueAt(row, 5).toString());
        Object dobVal = tableModel.getValueAt(row, 6);
        dobField.setText(dobVal == null ? "" : dobVal.toString());
        idField.setEditable(false); // customer_id is the PK
    }

    private void addCustomer() {
        try {
            Customer customer = readFormAsCustomer();
            customerDAO.addCustomer(customer);
            UIUtils.showSuccess(this, "Customer added successfully.");
            refreshTable();
            clearForm();
        } catch (SQLException e) {
            showError("Failed to add customer: " + e.getMessage());
        } catch (IllegalArgumentException e) {
            showError("DOB must be in yyyy-MM-dd format.");
        }
    }

    private void updateCustomer() {
        if (table.getSelectedRow() == -1) {
            showError("Select a customer in the table first.");
            return;
        }
        try {
            Customer customer = readFormAsCustomer();
            customerDAO.updateCustomer(customer);
            UIUtils.showSuccess(this, "Customer updated successfully.");
            refreshTable();
            clearForm();
        } catch (SQLException e) {
            showError("Failed to update customer: " + e.getMessage());
        } catch (IllegalArgumentException e) {
            showError("DOB must be in yyyy-MM-dd format.");
        }
    }

    private void deleteCustomer() {
        if (table.getSelectedRow() == -1) {
            showError("Select a customer in the table first.");
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(this,
                "Delete customer '" + idField.getText() + "'? This also removes their membership.",
                "Confirm Delete", JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) return;

        try {
            customerDAO.deleteCustomer(idField.getText());
            UIUtils.showSuccess(this, "Customer deleted successfully.");
            refreshTable();
            clearForm();
        } catch (SQLException e) {
            showError("Failed to delete customer: " + e.getMessage());
        }
    }

    private Customer readFormAsCustomer() {
        Date dob = dobField.getText().trim().isEmpty() ? null : Date.valueOf(dobField.getText().trim());
        return new Customer(
                idField.getText().trim(),
                nameField.getText().trim(),
                surnameField.getText().trim(),
                idNumberField.getText().trim(),
                (String) genderBox.getSelectedItem(),
                emailField.getText().trim(),
                dob
        );
    }

    private void clearForm() {
        idField.setText("");
        nameField.setText("");
        surnameField.setText("");
        idNumberField.setText("");
        genderBox.setSelectedIndex(0);
        emailField.setText("");
        dobField.setText("");
        idField.setEditable(true);
        table.clearSelection();
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Error", JOptionPane.ERROR_MESSAGE);
    }
}