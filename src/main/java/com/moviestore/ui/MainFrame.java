package com.moviestore.ui;

import com.formdev.flatlaf.FlatDarkLaf;
import com.formdev.flatlaf.FlatLightLaf;

import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;

import javax.swing.plaf.FontUIResource;

public class MainFrame extends JFrame {

    private CardLayout cardLayout;
    private JPanel cardPanel;
    private JPanel sidebar;
    private JButton activeButton;
    private JButton themeToggleButton;
    private boolean darkMode = false;

    public MainFrame() {
        setTitle("Movie Rental Management System");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1000, 650);
        setLocationRelativeTo(null);
        setIconImage(createAppIcon());
        setLayout(new BorderLayout());

        cardLayout = new CardLayout();
        cardPanel = new JPanel(cardLayout);

        cardPanel.add(new WelcomePanel(this::enterSystem), "WELCOME");
        cardPanel.add(new MovieCRUDPanel(), "MOVIE");
        cardPanel.add(new CustomerCRUDPanel(), "CUSTOMER");
        cardPanel.add(new StaffCRUDPanel(), "STAFF");
        cardPanel.add(new OrderRentalCRUDPanel(), "ORDER");
        cardPanel.add(new TopCustomersReportPanel(), "REPORT1");
        cardPanel.add(new LateFinesReportPanel(), "REPORT2");
        cardPanel.add(new StaffPerformanceReportPanel(), "REPORT3");
        cardLayout.show(cardPanel, "WELCOME");

        sidebar = buildSidebar(); // built now, but not added to the frame yet

        add(cardPanel, BorderLayout.CENTER); // no sidebar added at startup
    }

    private void enterSystem() {
        add(sidebar, BorderLayout.WEST);
        cardLayout.show(cardPanel, "MOVIE");
        revalidate();
        repaint();
    }

    private JPanel buildSidebar() {
        JPanel sidebar = new JPanel();
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBorder(BorderFactory.createEmptyBorder(15, 12, 15, 12));
        sidebar.setPreferredSize(new Dimension(200, 0));

        JLabel appTitle = new JLabel("Movie Rental");
        appTitle.setFont(appTitle.getFont().deriveFont(Font.BOLD, 18f));
        appTitle.setAlignmentX(Component.LEFT_ALIGNMENT);
        sidebar.add(appTitle);
        sidebar.add(Box.createVerticalStrut(20));

        sidebar.add(sectionLabel("MANAGEMENT"));
        sidebar.add(navButton("Movies", "MOVIE"));
        sidebar.add(navButton("Customers", "CUSTOMER"));
        sidebar.add(navButton("Staff", "STAFF"));
        sidebar.add(navButton("Orders / Rentals", "ORDER"));

        sidebar.add(Box.createVerticalStrut(20));
        sidebar.add(sectionLabel("REPORTS"));
        sidebar.add(navButton("Top Customers", "REPORT1"));
        sidebar.add(navButton("Late Fines", "REPORT2"));
        sidebar.add(navButton("Staff Performance", "REPORT3"));

        // Pushes everything below this down to the bottom of the sidebar
        sidebar.add(Box.createVerticalGlue());

        sidebar.add(new JSeparator());
        sidebar.add(Box.createVerticalStrut(8));

        themeToggleButton = new JButton("Dark Mode");
        themeToggleButton.setAlignmentX(Component.LEFT_ALIGNMENT);
        themeToggleButton.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        themeToggleButton.setHorizontalAlignment(SwingConstants.LEFT);
        themeToggleButton.setFocusPainted(false);
        themeToggleButton.addActionListener(e -> toggleTheme());
        sidebar.add(themeToggleButton);

        return sidebar;
    }

    private void toggleTheme() {
        darkMode = !darkMode;
        try {
            if (darkMode) {
                UIManager.setLookAndFeel(new FlatDarkLaf());
                themeToggleButton.setText("Light Mode");
            } else {
                UIManager.setLookAndFeel(new FlatLightLaf());
                themeToggleButton.setText("Dark Mode");
            }
            // Re-applies the new L&F to every already-built component,
            // instead of requiring the app to be restarted
            UIManager.put("Component.accentColor", new Color(0xFF8F00));
            SwingUtilities.updateComponentTreeUI(this);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private JLabel sectionLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(label.getFont().deriveFont(Font.BOLD, 11f));
        label.setForeground(Color.GRAY);
        label.setAlignmentX(Component.LEFT_ALIGNMENT);
        label.setBorder(BorderFactory.createEmptyBorder(0, 4, 6, 0));
        return label;
    }

    private JButton navButton(String label, String cardName) {
        JButton button = new JButton(label);
        button.setAlignmentX(Component.LEFT_ALIGNMENT);
        button.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        button.setHorizontalAlignment(SwingConstants.LEFT);
        button.setFocusPainted(false);

        button.addActionListener(e -> {
            cardLayout.show(cardPanel, cardName);
            setActiveButton(button);
        });

        button.putClientProperty("JButton.buttonType", "borderless");

        return button;
    }

    private void setActiveButton(JButton button) {
        if (activeButton != null) {
            activeButton.putClientProperty("JButton.buttonType", "borderless");
            activeButton.setFont(activeButton.getFont().deriveFont(Font.PLAIN));
        }
        button.putClientProperty("JButton.buttonType", "roundRect");
        button.setFont(button.getFont().deriveFont(Font.BOLD));
        activeButton = button;
    }

    private Image createAppIcon() {
        int size = 32;
        BufferedImage icon = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = icon.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        g.setColor(new Color(0x2D5BFF));
        g.fillRoundRect(0, 0, size, size, 8, 8);

        g.setColor(Color.WHITE);
        g.setFont(new Font("SansSerif", Font.BOLD, 18));
        FontMetrics fm = g.getFontMetrics();
        String text = "M";
        int x = (size - fm.stringWidth(text)) / 2;
        int y = (size - fm.getHeight()) / 2 + fm.getAscent();
        g.drawString(text, x, y);

        g.dispose();
        return icon;
    }
    
    private static void setGlobalFont(Font font) {
        FontUIResource fontResource = new FontUIResource(font);
        for (Object key : UIManager.getLookAndFeelDefaults().keySet()) {
            if (UIManager.get(key) instanceof Font) {
                UIManager.put(key, fontResource);
            }
        }
    }

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(new FlatLightLaf());
            UIManager.put("Component.accentColor", new Color(0xFF8F00));
            UIManager.put("Table.rowHeight", 28);
            UIManager.put("Button.arc", 8);
            UIManager.put("Component.arc", 8);
            setGlobalFont(new Font("Segoe UI", Font.PLAIN, 13));
        } catch (Exception e) {
            e.printStackTrace();
        }
        SwingUtilities.invokeLater(() -> new MainFrame().setVisible(true));
    }
}