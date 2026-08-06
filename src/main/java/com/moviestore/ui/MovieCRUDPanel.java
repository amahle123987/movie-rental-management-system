package com.moviestore.ui;

import com.moviestore.util.UIUtils;
import com.moviestore.dao.MovieDAO;
import com.moviestore.model.Movie;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.util.List;

public class MovieCRUDPanel extends JPanel {

    private final MovieDAO movieDAO = new MovieDAO();

    private JTable table;
    private DefaultTableModel tableModel;

    private JTextField titleField, genreField, yearField, ratingField, durationField;

    public MovieCRUDPanel() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // --- Table ---
        tableModel = new DefaultTableModel(new String[]{"Title", "Genre", "Year", "Rating", "Duration"}, 0) {
            @Override
            public boolean isCellEditable(int row, int col) { return false; }
        };
        table = new JTable(tableModel);
        table.setSelectionBackground(new Color(0xA9A9A9));
        table.setSelectionForeground(Color.BLACK);
        table.setAutoCreateRowSorter(true);
        table.getSelectionModel().addListSelectionListener(e -> populateFormFromSelection());
        add(new JScrollPane(table), BorderLayout.CENTER);

        // --- Form ---
        JPanel formPanel = new JPanel(new GridLayout(2, 5, 5, 5));
        titleField = new JTextField();
        genreField = new JTextField();
        yearField = new JTextField();
        ratingField = new JTextField();
        durationField = new JTextField();

        formPanel.add(new JLabel("Title"));
        formPanel.add(new JLabel("Genre"));
        formPanel.add(new JLabel("Year"));
        formPanel.add(new JLabel("Rating"));
        formPanel.add(new JLabel("Duration"));
        formPanel.add(titleField);
        formPanel.add(genreField);
        formPanel.add(yearField);
        formPanel.add(ratingField);
        formPanel.add(durationField);

        // --- Buttons ---
        JPanel buttonPanel = new JPanel();
        JButton addBtn = new JButton("Add");
        JButton updateBtn = new JButton("Update");
        JButton deleteBtn = new JButton("Delete");
        JButton clearBtn = new JButton("Clear");
        buttonPanel.add(addBtn);
        buttonPanel.add(updateBtn);
        buttonPanel.add(deleteBtn);
        buttonPanel.add(clearBtn);

        JPanel southPanel = new JPanel(new BorderLayout());
        southPanel.add(formPanel, BorderLayout.CENTER);
        southPanel.add(buttonPanel, BorderLayout.SOUTH);
        add(southPanel, BorderLayout.SOUTH);

        addBtn.addActionListener(e -> addMovie());
        updateBtn.addActionListener(e -> updateMovie());
        deleteBtn.addActionListener(e -> deleteMovie());
        clearBtn.addActionListener(e -> clearForm());

        refreshTable();
    }

    private void refreshTable() {
        tableModel.setRowCount(0);
        try {
            List<Movie> movies = movieDAO.getAllMovies();
            for (Movie m : movies) {
                tableModel.addRow(new Object[]{
                        m.getTitle(), m.getGenre(), m.getReleaseYear(), m.getRating(), m.getDuration()
                });
            }
        } catch (SQLException e) {
            showError("Failed to load movies: " + e.getMessage());
        }
    }

    private void populateFormFromSelection() {
        int row = table.getSelectedRow();
        if (row == -1) return;
        titleField.setText(tableModel.getValueAt(row, 0).toString());
        genreField.setText(tableModel.getValueAt(row, 1).toString());
        yearField.setText(tableModel.getValueAt(row, 2).toString());
        ratingField.setText(tableModel.getValueAt(row, 3).toString());
        durationField.setText(tableModel.getValueAt(row, 4).toString());
        titleField.setEditable(false); // title is the PK — lock it once selected
    }

    private void addMovie() {
        try {
            Movie movie = readFormAsMovie();
            movieDAO.addMovie(movie);
            UIUtils.showSuccess(this, "Movie added successfully.");
            refreshTable();
            clearForm();
        } catch (SQLException e) {
            showError("Failed to add movie: " + e.getMessage());
        } catch (NumberFormatException e) {
            showError("Year and Duration must be numbers.");
        }
    }

    private void updateMovie() {
        if (table.getSelectedRow() == -1) {
            showError("Select a movie in the table first.");
            return;
        }
        try {
            Movie movie = readFormAsMovie();
            movieDAO.updateMovie(movie);
            UIUtils.showSuccess(this, "Movie updated successfully.");
            refreshTable();
            clearForm();
        } catch (SQLException e) {
            showError("Failed to update movie: " + e.getMessage());
        } catch (NumberFormatException e) {
            showError("Year and Duration must be numbers.");
        }
    }

    private void deleteMovie() {
        if (table.getSelectedRow() == -1) {
            showError("Select a movie in the table first.");
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(this,
                "Delete movie '" + titleField.getText() + "'?", "Confirm Delete",
                JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) return;

        try {
            movieDAO.deleteMovie(titleField.getText());
            UIUtils.showSuccess(this, "Movie deleted successfully.");
            refreshTable();
            clearForm();
        } catch (SQLException e) {
            showError("Failed to delete movie: " + e.getMessage());
        }
    }

    private Movie readFormAsMovie() {
        return new Movie(
                titleField.getText().trim(),
                genreField.getText().trim(),
                Integer.parseInt(yearField.getText().trim()),
                ratingField.getText().trim(),
                Integer.parseInt(durationField.getText().trim())
        );
    }

    private void clearForm() {
        titleField.setText("");
        genreField.setText("");
        yearField.setText("");
        ratingField.setText("");
        durationField.setText("");
        titleField.setEditable(true);
        table.clearSelection();
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Error", JOptionPane.ERROR_MESSAGE);
    }
}