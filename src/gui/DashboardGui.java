package gui;

import constants.CommonComponents;
import javax.swing.*;
import java.awt.*;

/**
 * DashboardGui serves as the main navigation hub for the Library Management
 * System.
 * It provides a visual interface for administrators to access Book management
 * and Borrowing records using high-fidelity image-based buttons.
 */
public class DashboardGui extends JFrame {
    // --- UI THEME CONFIGURATION ---
    private final String username;
    private final Color BG_COLOR = new Color(252, 250, 245); // Warm parchment background
    private final Color TEXT_COLOR = new Color(95, 55, 56); // Signature Burgundy accent

    public DashboardGui(String username) {
        super(CommonComponents.APP_NAME);
        this.username = username;

        // Window Configuration
        setSize(CommonComponents.APP_SIZE[0], CommonComponents.APP_SIZE[1]);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setResizable(false);

        // Apply Global Layout & Theme to ContentPane
        getContentPane().setBackground(BG_COLOR);
        setLayout(new BorderLayout(0, 10));

        addGUIComponents();

        // Display the dashboard once components are fully loaded
        setVisible(true);
    }

    /**
     * Orchestrates the assembly of the dashboard's visual elements.
     */
    private void addGUIComponents() {
        // --- 1. WELCOME HEADER ---
        // Displayed at the top (NORTH) with custom sans-serif typography
        JLabel header = new JLabel("Welcome to The Library Management, " + username + " !", JLabel.CENTER);
        header.setFont(new Font("sans-serif", Font.BOLD | Font.ITALIC, 30));
        header.setForeground(TEXT_COLOR);
        header.setBorder(BorderFactory.createEmptyBorder(50, 0, 0, 0)); // Top padding for breathing room

        // --- 2. ACTION NAVIGATION PANEL ---
        // Uses FlowLayout to arrange image buttons side-by-side in the center
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 40, 20));
        buttonPanel.setOpaque(false); // Allows the frame's background color to show through

        // Navigation: Book Management Module
        buttonPanel.add(createIconButton("src/data/booksbtn.png", e -> {
            new BooksGui(username).setVisible(true);
            this.dispose(); // Release resources of current window
        }));

        // Navigation: Borrowing/Lending Module
        buttonPanel.add(createIconButton("src/data/borrowbtn.png", e -> {
            new BorrowGui(username).setVisible(true);
            this.dispose();
        }));

        // Assemble modules into the BorderLayout
        add(header, BorderLayout.NORTH);
        add(buttonPanel, BorderLayout.CENTER);
    }

    /**
     * Factory method to generate styled, interactive image-based buttons.
     * * @param path The relative file path to the image asset.
     * 
     * @param action Lambda expression defining the button's click behavior.
     * @return A fully configured JButton with hover effects and no default borders.
     */
    private JButton createIconButton(String path, java.awt.event.ActionListener action) {
        JButton button = new JButton();
        try {
            // Load and smooth-scale icon to maintain high resolution at 250x250
            ImageIcon icon = new ImageIcon(path);
            Image img = icon.getImage().getScaledInstance(250, 250, Image.SCALE_SMOOTH);
            button.setIcon(new ImageIcon(img));
        } catch (Exception e) {
            // Fallback display if image asset is missing
            button.setText("Image Not Found");
        }

        // Functional Setup
        button.addActionListener(action);

        // Aesthetic Cleanup: Removes standard 'button' artifacts for a clean graphic
        // look
        button.setContentAreaFilled(false); // Removes background fill
        button.setBorderPainted(false); // Removes the default square border
        button.setFocusPainted(false); // Removes the dotted 'focus' ring
        button.setCursor(new Cursor(Cursor.HAND_CURSOR)); // Visual cue for clickability

        return button;
    }
}