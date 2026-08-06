package com.moviestore.ui;

import javax.swing.*;
import java.awt.*;

public class WelcomePanel extends JPanel {

    public WelcomePanel(Runnable onEnter) {
        setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.insets = new Insets(8, 0, 8, 0);

        JLabel title = new JLabel("Movie Rental Management System");
        title.setFont(title.getFont().deriveFont(Font.BOLD, 28f));
        gbc.gridy = 0;
        add(title, gbc);

        JLabel subtitle = new JLabel("Manage movies, customers, staff, and rentals in one place.");
        subtitle.setFont(subtitle.getFont().deriveFont(Font.PLAIN, 14f));
        subtitle.setForeground(Color.GRAY);
        gbc.gridy = 1;
        add(subtitle, gbc);

        JButton enterButton = new JButton("Enter System");
        enterButton.setFont(enterButton.getFont().deriveFont(Font.BOLD, 14f));
        enterButton.setPreferredSize(new Dimension(160, 40));
        enterButton.addActionListener(e -> onEnter.run());
        gbc.gridy = 2;
        gbc.insets = new Insets(24, 0, 8, 0);
        add(enterButton, gbc);
    }
}