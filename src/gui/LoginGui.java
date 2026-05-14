package gui;

import constants.CommonComponents;
import model.Admin;

import javax.swing.*;
import javax.swing.border.Border;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

/**
 * LoginGui provides the user interface for administrator authentication.
 * It features a custom theme with rounded components and modern interactivity.
 */
public class LoginGui extends JFrame {

    // --- UI THEME CONSTANTS ---
    // Centralized styling constants allow for easy theme adjustments in one place.
    private final Color BG_COLOR = new Color(252, 250, 245);
    private final Color THEME_COLOR = new Color(95, 55, 56); // Deep Burgundy
    private final Color HOVER_COLOR = new Color(120, 75, 76); // Lighter shade for interaction
    private final Font HEADER_FONT = new Font("sans-serif", Font.ITALIC, 28);
    private final Font LABEL_FONT = new Font("sans-serif", Font.PLAIN, 18);
    private final Font INPUT_FONT = new Font("sans-serif", Font.PLAIN, 16);

    public LoginGui() {
        // Initialize frame with global application constants
        super(CommonComponents.APP_NAME);
        setSize(CommonComponents.APP_SIZE[0], CommonComponents.APP_SIZE[1]);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setResizable(false);
        setLocationRelativeTo(null); // Center frame on screen

        addGUIComponents();
    }

    public void addGUIComponents() {
        // Main container using GridBagLayout for flexible centering
        JPanel mainPanel = new JPanel(new GridBagLayout());
        mainPanel.setBackground(BG_COLOR);
        GridBagConstraints gbc = new GridBagConstraints();

        // --- 1. HEADER SECTION ---
        JLabel headerLabel = new JLabel("The Library Management");
        headerLabel.setFont(HEADER_FONT);
        headerLabel.setForeground(THEME_COLOR);
        gbc.gridy = 0; // First row
        gbc.insets = new Insets(0, 0, 40, 0); // Bottom margin to separate from form
        mainPanel.add(headerLabel, gbc);

        // --- 2. INTERNAL FORM PANEL ---
        // Nested panel to group labels and input fields together tightly
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBackground(BG_COLOR);
        GridBagConstraints fgbc = new GridBagConstraints();
        fgbc.insets = new Insets(10, 0, 10, 10); // Standard spacing between form elements

        // Username components
        JLabel usernameLabel = new JLabel("Username: ");
        usernameLabel.setFont(LABEL_FONT);
        usernameLabel.setForeground(THEME_COLOR);
        fgbc.gridx = 0;
        fgbc.gridy = 0;
        fgbc.anchor = GridBagConstraints.EAST;
        formPanel.add(usernameLabel, fgbc);

        JTextField usernameTextField = createStyledField(false);
        fgbc.gridx = 1;
        fgbc.anchor = GridBagConstraints.WEST;
        formPanel.add(usernameTextField, fgbc);

        // Password components
        JLabel passwordLabel = new JLabel("Password: ");
        passwordLabel.setFont(LABEL_FONT);
        passwordLabel.setForeground(THEME_COLOR);
        fgbc.gridx = 0;
        fgbc.gridy = 1;
        fgbc.anchor = GridBagConstraints.EAST;
        formPanel.add(passwordLabel, fgbc);

        JPasswordField passwordTextField = (JPasswordField) createStyledField(true);
        fgbc.gridx = 1;
        fgbc.anchor = GridBagConstraints.WEST;
        formPanel.add(passwordTextField, fgbc);

        // Add the completed form panel to the main container
        gbc.gridy = 1; // Second row
        gbc.insets = new Insets(0, 0, 0, 0);
        mainPanel.add(formPanel, gbc);

        // --- 3. LOGIN BUTTON SECTION ---
        JButton loginButton = new JButton("Login");
        loginButton.setFont(new Font("sans-serif", Font.ITALIC, 18));
        loginButton.setPreferredSize(new Dimension(250, 45));
        loginButton.setBackground(THEME_COLOR);
        loginButton.setForeground(Color.WHITE);
        loginButton.setFocusable(false);

        // Prepare button for custom painting (removes default square styling)
        loginButton.setContentAreaFilled(false);
        loginButton.setBorder(new RoundedBorder(15));

        // Interaction: Hover effects to improve User Experience (UX)
        loginButton.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) {
                loginButton.setBackground(HOVER_COLOR);
                loginButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
            }

            public void mouseExited(MouseEvent e) {
                loginButton.setBackground(THEME_COLOR);
                loginButton.setCursor(new Cursor(Cursor.DEFAULT_CURSOR));
            }
        });

        // Painting Logic: Renders a smooth rounded background for the button
        loginButton.setUI(new javax.swing.plaf.basic.BasicButtonUI() {
            @Override
            public void paint(Graphics g, JComponent c) {
                Graphics2D g2 = (Graphics2D) g.create();
                // Enable anti-aliasing for smooth, non-pixelated edges
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(c.getBackground());
                g2.fillRoundRect(0, 0, c.getWidth(), c.getHeight(), 15, 15);
                super.paint(g2, c);
                g2.dispose();
            }
        });

        // Positioning the button with a specific indent to the right
        gbc.gridy = 2; // Third row
        gbc.anchor = GridBagConstraints.EAST;
        gbc.insets = new Insets(30, 0, 0, 10);
        mainPanel.add(loginButton, gbc);

        // --- 4. ACTION LOGIC ---
        loginButton.addActionListener(e -> {
            // Set basic Popup styling
            UIManager.put("OptionPane.background", BG_COLOR);
            UIManager.put("Panel.background", BG_COLOR);
            UIManager.put("OptionPane.messageFont", new Font("sans-serif", Font.BOLD, 14));
            UIManager.put("OptionPane.messageForeground", THEME_COLOR);

            // 1. Create a custom Rounded OK Button
            JButton okButton = new JButton("OK") {
                @Override
                protected void paintComponent(Graphics g) {
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                    g2.setColor(getBackground());
                    g2.fillRoundRect(0, 0, getWidth(), getHeight(), 15, 15);
                    super.paintComponent(g2);
                    g2.dispose();
                }
            };

            // 2. Standard Styling
            okButton.setFont(new Font("sans-serif", Font.BOLD, 13));
            okButton.setPreferredSize(new Dimension(90, 35));
            okButton.setBackground(THEME_COLOR);
            okButton.setForeground(Color.WHITE);
            okButton.setFocusable(false);
            okButton.setContentAreaFilled(false);
            okButton.setBorder(BorderFactory.createEmptyBorder());

            // 3. ADD HOVER EFFECT (Matching Login Button)
            okButton.addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent me) {
                    okButton.setBackground(HOVER_COLOR);
                    okButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
                }

                @Override
                public void mouseExited(MouseEvent me) {
                    okButton.setBackground(THEME_COLOR);
                    okButton.setCursor(new Cursor(Cursor.DEFAULT_CURSOR));
                }
            });

            // 4. Close logic
            okButton.addActionListener(ae -> {
                Window w = SwingUtilities.getWindowAncestor(okButton);
                if (w != null)
                    w.dispose();
            });

            String inputUsername = usernameTextField.getText();
            String inputPassword = new String(passwordTextField.getPassword());

            // 5. Show Dialog
            if (Admin.CheckLogin(inputUsername, inputPassword)) {
                JOptionPane.showOptionDialog(this, "Successfully Login!", "Success",
                        JOptionPane.DEFAULT_OPTION, JOptionPane.INFORMATION_MESSAGE,
                        null, new Object[] { okButton }, okButton);

                new DashboardGui(inputUsername).setVisible(true);
                this.dispose();
            } else {
                JOptionPane.showOptionDialog(this, "Failed to Login!", "Error",
                        JOptionPane.DEFAULT_OPTION, JOptionPane.ERROR_MESSAGE,
                        null, new Object[] { okButton }, okButton);
            }
        });

        this.getContentPane().add(mainPanel);
    }

    /**
     * Helper method to generate uniformly styled input fields.
     * Reduces code duplication and ensures visual consistency.
     */
    private JTextField createStyledField(boolean isPassword) {
        JTextField field = isPassword ? new JPasswordField() : new JTextField();
        field.setFont(INPUT_FONT);
        field.setPreferredSize(new Dimension(250, 40));
        field.setForeground(THEME_COLOR);
        field.setBorder(new RoundedBorder(15));
        return field;
    }
}

/**
 * Custom Border implementation to draw rounded corners.
 * Uses Graphics2D for high-quality rendering.
 */
class RoundedBorder implements Border {
    private final int radius;

    RoundedBorder(int radius) {
        this.radius = radius;
    }

    // Provides internal padding so text doesn't touch the rounded edges
    @Override
    public Insets getBorderInsets(Component c) {
        return new Insets(8, 15, 8, 15);
    }

    @Override
    public boolean isBorderOpaque() {
        return false;
    }

    @Override
    public void paintBorder(Component c, Graphics g, int x, int y, int width, int height) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(new Color(200, 200, 200)); // Light grey border line
        g2.drawRoundRect(x, y, width - 1, height - 1, radius, radius);
        g2.dispose();
    }
}