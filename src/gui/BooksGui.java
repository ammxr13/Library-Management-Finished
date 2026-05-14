package gui;

import constants.CommonComponents;
import model.Books;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.*;
import java.util.List;
import java.util.function.Consumer;

public class BooksGui extends JFrame {

    // --- UI THEME CONSTANTS ---
    private static final Color THEME_COLOR = new Color(95, 55, 56);
    private static final Color HOVER_COLOR = new Color(120, 75, 76);
    private static final Color BG_COLOR = new Color(252, 250, 245);
    private static final Color BORDER_COLOR = new Color(210, 210, 210);

    private static final Font LABEL_FONT = new Font("sans-serif", Font.BOLD, 14);
    private static final Font HEADER_FONT = new Font("sans-serif", Font.ITALIC, 28);

    private JTextField bookIDField, titleField, authorField, quantityField;
    private JComboBox<String> categoryBox;
    private JTable bookTable;
    private DefaultTableModel tableModel;
    private JButton addButton;
    private final String currentUser;

    public BooksGui(String username) {
        super(CommonComponents.APP_NAME);
        this.currentUser = username;

        setSize(CommonComponents.APP_SIZE[0], CommonComponents.APP_SIZE[1]);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setResizable(false);

        addGuiComponents();
        loadBooksToTable();
        setVisible(true);
    }

    private void addGuiComponents() {
        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(BG_COLOR);

        // --- TOP PANEL ---
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setBackground(THEME_COLOR);
        topPanel.setPreferredSize(new Dimension(0, 60));

        JButton backButton = createStyledButton("<", 60, 40);
        backButton.setFont(new Font("sans-serif", Font.BOLD, 24));
        backButton.addActionListener(e -> {
            new DashboardGui(currentUser);
            this.dispose();
        });

        JLabel header = new JLabel("Library Inventory", JLabel.LEFT);
        header.setBorder(BorderFactory.createEmptyBorder(0, 20, 0, 0));
        header.setFont(HEADER_FONT);
        header.setForeground(Color.WHITE);

        JPanel controlPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 20));
        controlPanel.setOpaque(false);

        // Top, Left, Bottom, Right
        controlPanel.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 5));

        JTextField searchField = createSearchField();
        addSimpleDocumentListener(searchField, this::filterBooks);

        JComboBox<String> sortBox = new JComboBox<>(new String[]{"Book ID", "Title", "Author", "Category", "Quantity"});
        sortBox.addActionListener(e -> sortBooks((String) sortBox.getSelectedItem()));

        controlPanel.add(new JLabel("Search:") {{ setForeground(Color.WHITE); }});
        controlPanel.add(searchField);
        controlPanel.add(new JLabel("Sort By:") {{ setForeground(Color.WHITE); }});
        controlPanel.add(sortBox);

        topPanel.add(backButton, BorderLayout.WEST);
        topPanel.add(header, BorderLayout.CENTER);
        topPanel.add(controlPanel, BorderLayout.EAST);

        // --- FORM PANEL ---
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBackground(BG_COLOR);
        formPanel.setBorder(new EmptyBorder(0, 20, 20, 20));
        formPanel.setPreferredSize(new Dimension(350, 0));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(0, 5, 20, 5);

        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2;
        JLabel formTitle = new JLabel("<html><u>Book Details</u></html>", SwingConstants.CENTER);
        formTitle.setFont(new Font("sans-serif", Font.BOLD | Font.ITALIC, 20));
        formTitle.setForeground(THEME_COLOR);
        formPanel.add(formTitle, gbc);

        gbc.gridwidth = 1;
        bookIDField = createFormInput(formPanel, "Book ID:", 2, gbc, false);
        bookIDField.setText(generateBookID());
        titleField = createFormInput(formPanel, "Title:", 3, gbc, true);
        authorField = createFormInput(formPanel, "Author:", 4, gbc, true);

        gbc.gridx = 0; gbc.gridy = 5;
        JLabel catLbl = new JLabel("Category:");
        catLbl.setFont(LABEL_FONT); catLbl.setForeground(THEME_COLOR);
        formPanel.add(catLbl, gbc);

        categoryBox = new JComboBox<>(new String[]{"Programming", "IT", "Science", "Business", "Comic", "Fiction"});
        categoryBox.setPreferredSize(new Dimension(150, 40));
        gbc.gridx = 1; formPanel.add(categoryBox, gbc);

        quantityField = createFormInput(formPanel, "Quantity:", 6, gbc, true);

        JPanel buttonGrid = new JPanel(new GridLayout(2, 2, 10, 10));
        buttonGrid.setOpaque(false);
        
        addButton = createStyledButton("Add", 100, 40);
        JButton updateButton = createStyledButton("Update", 100, 40);
        JButton deleteButton = createStyledButton("Delete", 100, 40);
        JButton clearButton = createStyledButton("Clear", 100, 40);

        addButton.addActionListener(e -> addBooks());
        updateButton.addActionListener(e -> updateBook());
        deleteButton.addActionListener(e -> deleteBook());
        clearButton.addActionListener(e -> clearForm());

        buttonGrid.add(addButton); buttonGrid.add(updateButton);
        buttonGrid.add(deleteButton); buttonGrid.add(clearButton);

        gbc.gridx = 0; gbc.gridy = 7; gbc.gridwidth = 2;
        gbc.insets = new Insets(10, 0, 0, 0);
        formPanel.add(buttonGrid, gbc);

        // --- TABLE PANEL ---
        tableModel = new DefaultTableModel(new String[]{"Book ID", "Title", "Author", "Category", "Qty"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        bookTable = new JTable(tableModel);
        styleTable(bookTable);

        JScrollPane scrollPane = new JScrollPane(bookTable);
        scrollPane.setBorder(BorderFactory.createEmptyBorder(0, 5, 0, 10));
        scrollPane.getViewport().setBackground(Color.WHITE);

        bookTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && bookTable.getSelectedRow() != -1) {
                fillFormFromTable();
                addButton.setEnabled(false);
            }
        });

        mainPanel.add(topPanel, BorderLayout.NORTH);
        mainPanel.add(formPanel, BorderLayout.WEST);
        mainPanel.add(scrollPane, BorderLayout.CENTER);
        add(mainPanel);
    }

    // --- CUSTOM POPUP LOGIC ---

    /**
     * Helper to show styled popups matching the Login page style.
     */
    private void showStyledMessage(String message, String title, int messageType) {
        // 1. Set global popup colors
        UIManager.put("OptionPane.background", Color.WHITE);
        UIManager.put("Panel.background", Color.WHITE);
        UIManager.put("OptionPane.messageFont", new Font("sans-serif", Font.BOLD, 14));
        UIManager.put("OptionPane.messageForeground", THEME_COLOR);

        // 2. Create the custom Rounded OK Button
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

        // 3. Style the button
        okButton.setFont(new Font("sans-serif", Font.BOLD, 13));
        okButton.setPreferredSize(new Dimension(90, 35));
        okButton.setBackground(THEME_COLOR);
        okButton.setForeground(Color.WHITE);
        okButton.setFocusable(false);
        okButton.setContentAreaFilled(false);
        okButton.setBorder(BorderFactory.createEmptyBorder());

        // 4. Add hover effect
        okButton.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent me) {
                okButton.setBackground(HOVER_COLOR);
                okButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
            }
            public void mouseExited(MouseEvent me) {
                okButton.setBackground(THEME_COLOR);
                okButton.setCursor(new Cursor(Cursor.DEFAULT_CURSOR));
            }
        });

        // 5. Logic to close dialog
        okButton.addActionListener(ae -> {
            Window w = SwingUtilities.getWindowAncestor(okButton);
            if (w != null) w.dispose();
        });

        // 6. Display the option dialog
        JOptionPane.showOptionDialog(this, message, title,
                JOptionPane.DEFAULT_OPTION, messageType,
                null, new Object[] { okButton }, okButton);
    }

    // --- DATA LOGIC (Updated to use showStyledMessage) ---

    private void addBooks() {
        try {
            String id = bookIDField.getText().trim();
            String title = titleField.getText().trim();
            String author = authorField.getText().trim();
            String category = categoryBox.getSelectedItem().toString();
            int qty = Integer.parseInt(quantityField.getText().trim());

            if (title.isEmpty() || author.isEmpty()) {
                showStyledMessage("Please fill in all fields!", "Input Error", JOptionPane.WARNING_MESSAGE);
                return;
            }

            new Books(id, title, author, category, qty).saveToFile();
            loadBooksToTable();
            clearForm();
            showStyledMessage("Book added successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
        } catch (NumberFormatException e) {
            showStyledMessage("Quantity must be a number!", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void updateBook() {
        int row = bookTable.getSelectedRow();
        if (row == -1) {
            showStyledMessage("Please select a book to update!", "Selection Error", JOptionPane.WARNING_MESSAGE);
            return;
        }

        List<Books> books = Books.loadBooksFromFile();
        String id = bookIDField.getText();
        for (int i = 0; i < books.size(); i++) {
            if (books.get(i).getBookID().equals(id)) {
                books.set(i, new Books(id, titleField.getText(), authorField.getText(), 
                        categoryBox.getSelectedItem().toString(), Integer.parseInt(quantityField.getText())));
                break;
            }
        }
        saveAll(books, "Book updated successfully!");
        loadBooksToTable();
    }

    private void deleteBook() {
        int row = bookTable.getSelectedRow();
        if (row == -1) {
            showStyledMessage("Please select a book to delete!", "Selection Error", JOptionPane.WARNING_MESSAGE);
            return;
        }
        String id = tableModel.getValueAt(row, 0).toString();
        List<Books> books = Books.loadBooksFromFile();
        books.removeIf(b -> b.getBookID().equals(id));
        saveAll(books, "Book deleted successfully!");
        loadBooksToTable();
    }

    private void saveAll(List<Books> books, String successMsg) {
        try (PrintWriter out = new PrintWriter(new BufferedWriter(new FileWriter("src/Data/Books.txt")))) {
            for (Books b : books) {
                out.println(b.getBookID() + "," + b.getTitle() + "," + b.getAuthor() + "," + b.getCategory() + "," + b.getQuantity());
            }
            loadBooksToTable();
            clearForm();
            showStyledMessage(successMsg, "Success", JOptionPane.INFORMATION_MESSAGE);
        } catch (IOException e) {
            showStyledMessage("File Error: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    // --- (Rest of helper methods: generateBookID, filterBooks, etc. remain same as before) ---
    
    private void clearForm() {
        bookIDField.setText(generateBookID());
        titleField.setText("");
        authorField.setText("");
        quantityField.setText("");
        categoryBox.setSelectedIndex(0);
        bookTable.clearSelection();
        addButton.setEnabled(true);
    }

    private String generateBookID() {
        int max = 0;
        List<Books> books = Books.loadBooksFromFile();
        for (Books b : books) {
            String id = b.getBookID();
            if (id.startsWith("BK")) {
                try {
                    int num = Integer.parseInt(id.substring(2));
                    if (num > max) max = num;
                } catch (Exception ignored) {}
            }
        }
        return String.format("BK%03d", max + 1);
    }

    private void filterBooks(String keyword) {
        tableModel.setRowCount(0);
        String key = keyword.toLowerCase();
        for (Books b : Books.loadBooksFromFile()) {
            if (b.getBookID().toLowerCase().contains(key) || b.getTitle().toLowerCase().contains(key)) {
                tableModel.addRow(new Object[]{b.getBookID(), b.getTitle(), b.getAuthor(), b.getCategory(), b.getQuantity()});
            }
        }
    }

    private void sortBooks(String criteria) {
        List<Books> books = Books.loadBooksFromFile();
        switch (criteria) {
            case "Book ID" -> books.sort((b1, b2) -> b1.getBookID().compareTo(b2.getBookID()));
            case "Title" -> books.sort((b1, b2) -> b1.getTitle().compareTo(b2.getTitle()));
            case "Author" -> books.sort((b1, b2) -> b1.getAuthor().compareTo(b2.getAuthor()));
            case "Quantity" -> books.sort((b1, b2) -> Integer.compare(b2.getQuantity(), b1.getQuantity()));
        }
        tableModel.setRowCount(0);
        for (Books b : books) tableModel.addRow(new Object[]{b.getBookID(), b.getTitle(), b.getAuthor(), b.getCategory(), b.getQuantity()});
    }

    private void loadBooksToTable() {
        tableModel.setRowCount(0);
        for (Books b : Books.loadBooksFromFile()) {
            tableModel.addRow(new Object[]{b.getBookID(), b.getTitle(), b.getAuthor(), b.getCategory(), b.getQuantity()});
        }
    }

    private void fillFormFromTable() {
        int row = bookTable.getSelectedRow();
        bookIDField.setText(tableModel.getValueAt(row, 0).toString());
        titleField.setText(tableModel.getValueAt(row, 1).toString());
        authorField.setText(tableModel.getValueAt(row, 2).toString());
        categoryBox.setSelectedItem(tableModel.getValueAt(row, 3).toString());
        quantityField.setText(tableModel.getValueAt(row, 4).toString());
    }

    private JTextField createFormInput(JPanel panel, String label, int row, GridBagConstraints gbc, boolean editable) {
        gbc.gridx = 0; gbc.gridy = row;
        JLabel lbl = new JLabel(label);
        lbl.setFont(LABEL_FONT); lbl.setForeground(THEME_COLOR);
        panel.add(lbl, gbc);

        gbc.gridx = 1;
        RoundedTextField field = new RoundedTextField(10);
        field.setEditable(editable);
        if(!editable) field.setBackground(new Color(240, 240, 240));
        field.setPreferredSize(new Dimension(150, 32));
        panel.add(field, gbc);
        return field;
    }

    private JButton createStyledButton(String text, int width, int height) {
        JButton btn = new JButton(text) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(getModel().isPressed() ? THEME_COLOR.darker() : getModel().isRollover() ? HOVER_COLOR : THEME_COLOR);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 20, 20);
                g2.setColor(Color.WHITE);
                FontMetrics fm = g2.getFontMetrics();
                g2.drawString(getText(), (getWidth() - fm.stringWidth(getText())) / 2, (getHeight() + fm.getAscent() - fm.getDescent()) / 2);
                g2.dispose();
            }
        };
        btn.setPreferredSize(new Dimension(width, height));
        btn.setFocusable(false); btn.setContentAreaFilled(false); btn.setBorderPainted(false);
        btn.setFont(new Font("sans-serif", Font.BOLD, 13)); btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return btn;
    }

    private JTextField createSearchField() {
        JTextField field = new JTextField(10) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(getBackground());
                g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 25, 25);
                super.paintComponent(g); g2.dispose();
            }
        };
        field.setOpaque(false); field.setBackground(Color.WHITE);
        field.setBorder(BorderFactory.createEmptyBorder(5, 12, 5, 12));
        return field;
    }

    private void addSimpleDocumentListener(JTextField field, Consumer<String> action) {
        field.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { action.accept(field.getText()); }
            public void removeUpdate(DocumentEvent e) { action.accept(field.getText()); }
            public void changedUpdate(DocumentEvent e) { action.accept(field.getText()); }
        });
    }

    private void styleTable(JTable table) {
        table.setRowHeight(35);
        table.setSelectionBackground(new Color(235, 225, 225));
        table.setBackground(Color.WHITE);
        table.setFillsViewportHeight(true);
        JTableHeader header = table.getTableHeader();
        header.setBackground(THEME_COLOR); header.setForeground(Color.WHITE);
        header.setFont(new Font("sans-serif", Font.BOLD, 15));
        header.setPreferredSize(new Dimension(0, 40));
    }

    private static class RoundedTextField extends JTextField {
        public RoundedTextField(int columns) {
            super(columns); setOpaque(false); setBackground(Color.WHITE);
            setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));
        }
        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(getBackground());
            g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 15, 15);
            g2.setColor(BORDER_COLOR);
            g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 15, 15);
            super.paintComponent(g); g2.dispose();
        }
    }
}