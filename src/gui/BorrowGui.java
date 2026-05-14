package gui;

import constants.CommonComponents;
import utils.DateLabelFormatter;
import model.Books;
import org.jdatepicker.impl.JDatePanelImpl;
import org.jdatepicker.impl.JDatePickerImpl;
import org.jdatepicker.impl.UtilDateModel;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.print.PrinterJob; // Added from Code B
import java.io.*;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;
import java.util.Date;
import java.util.List;
import java.util.Properties;

public class BorrowGui extends JFrame {

    // --- UI THEME CONSTANTS (Code A Design) ---
    private static final Color THEME_COLOR = new Color(95, 55, 56);
    private static final Color HOVER_COLOR = new Color(120, 75, 76);
    private static final Color BG_COLOR = new Color(252, 250, 245);
    private static final Font LABEL_FONT = new Font("sans-serif", Font.BOLD, 14);

    // --- COMPONENTS ---
    private CardLayout cardLayout;
    private JPanel contentCards;
    private JButton navBorrowBtn, navReturnBtn;
    private String currentUser;
    private JTextField bookTitleField, borrowerNameField, icField, phoneNumberField;
    private JComboBox<String> bookComboBox;
    private JButton borrowButton, clearButton;
    private JTable borrowTable;
    private DefaultTableModel tableModel, returnTableModel;
    private JDatePickerImpl datePicker;
    private JPanel borrowPanel, returnPanel;

    public BorrowGui(String username) {
        super(CommonComponents.APP_NAME);
        this.currentUser = username;

        setSize(CommonComponents.APP_SIZE[0], CommonComponents.APP_SIZE[1]);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        addGuiComponents();
        setVisible(true);
    }

    private void addGuiComponents() {
        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(BG_COLOR);

        // --- TOP NAVIGATION BAR ---
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setBackground(THEME_COLOR);
        topPanel.setPreferredSize(new Dimension(0, 60));

        JButton backButton = createStyledButton("<", 60, 40);
        backButton.setFont(new Font("sans-serif", Font.BOLD, 24));
        backButton.addActionListener(e -> {
            new DashboardGui(currentUser);
            this.dispose();
        });

        JPanel navContainer = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 13));
        navContainer.setOpaque(false);
        navBorrowBtn = createNavButton("BORROW", true);
        navReturnBtn = createNavButton("RETURN", false);

        navBorrowBtn.addActionListener(e -> switchTab("BORROW"));
        navReturnBtn.addActionListener(e -> switchTab("RETURN"));

        navContainer.add(navBorrowBtn);
        navContainer.add(navReturnBtn);

        topPanel.add(backButton, BorderLayout.WEST);
        topPanel.add(navContainer, BorderLayout.CENTER);

        cardLayout = new CardLayout();
        contentCards = new JPanel(cardLayout);

        setupBorrowPanel();
        setupReturnPanel();

        contentCards.add(borrowPanel, "BORROW");
        contentCards.add(returnPanel, "RETURN");

        mainPanel.add(topPanel, BorderLayout.NORTH);
        mainPanel.add(contentCards, BorderLayout.CENTER);
        add(mainPanel);

        loadBorrowList();
        switchTab("BORROW");
    }

    private void setupBorrowPanel() {
        borrowPanel = new JPanel(new BorderLayout());
        borrowPanel.setBackground(BG_COLOR);

        JPanel borrowFormPanel = new JPanel(new GridBagLayout());
        borrowFormPanel.setBackground(BG_COLOR);
        borrowFormPanel.setBorder(new EmptyBorder(20, 20, 20, 20));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(10, 5, 10, 5);

        gbc.gridx = 0; gbc.gridy = 0;
        borrowFormPanel.add(createLabel("Book ID:"), gbc);
        bookComboBox = new JComboBox<>();
        bookComboBox.setBackground(Color.WHITE);
        loadBooksToCombo();
        bookComboBox.addActionListener(e -> {
            String selected = (String) bookComboBox.getSelectedItem();
            if (selected != null) {
                bookTitleField.setText(selected.split(" - ")[1]);
            }
        });
        gbc.gridx = 1;
        borrowFormPanel.add(bookComboBox, gbc);

        bookTitleField = createFormInput(borrowFormPanel, "Book Title:", 1, gbc, false);
        borrowerNameField = createFormInput(borrowFormPanel, "Name:", 2, gbc, true);
        phoneNumberField = createFormInput(borrowFormPanel, "Phone Number:", 3, gbc, true);
        icField = createFormInput(borrowFormPanel, "IC Number:", 4, gbc, true);

        gbc.gridx = 0; gbc.gridy = 5;
        borrowFormPanel.add(createLabel("Borrow Date:"), gbc);
        UtilDateModel model = new UtilDateModel();
        Properties p = new Properties();
        p.put("text.today", "Today");
        JDatePanelImpl datePanel = new JDatePanelImpl(model, p);
        datePicker = new JDatePickerImpl(datePanel, new DateLabelFormatter());
        gbc.gridx = 1;
        borrowFormPanel.add(datePicker, gbc);

        JPanel buttonsPanel = new JPanel(new GridLayout(1, 2, 10, 10));
        buttonsPanel.setOpaque(false);
        borrowButton = createStyledButton("Borrow Book", 120, 40);
        clearButton = createStyledButton("Clear", 120, 40);
        borrowButton.addActionListener(e -> addBorrowRecord());
        clearButton.addActionListener(e -> clearFields());
        buttonsPanel.add(clearButton);
        buttonsPanel.add(borrowButton);

        gbc.gridx = 0; gbc.gridy = 6; gbc.gridwidth = 2;
        gbc.insets = new Insets(20, 0, 0, 0);
        borrowFormPanel.add(buttonsPanel, gbc);

        String[] columns = { "Borrow ID", "Book ID", "Name", "IC", "Phone", "Borrow Date" };
        tableModel = new DefaultTableModel(columns, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        borrowTable = new JTable(tableModel);
        styleTable(borrowTable);
        borrowTable.setBackground(Color.WHITE);

        JScrollPane tableScroll = new JScrollPane(borrowTable);
        tableScroll.getViewport().setBackground(Color.WHITE);
        tableScroll.setPreferredSize(new Dimension(450, 0));
        tableScroll.setBorder(BorderFactory.createTitledBorder("Active Borrows"));

        borrowPanel.add(borrowFormPanel, BorderLayout.WEST);
        borrowPanel.add(tableScroll, BorderLayout.CENTER);
    }

    private void setupReturnPanel() {
        returnPanel = new JPanel(new BorderLayout());
        returnPanel.setBackground(BG_COLOR);

        UtilDateModel returnModel = new UtilDateModel();
        Properties p = new Properties();
        p.put("text.today", "Today");
        JDatePanelImpl returnDatePanel = new JDatePanelImpl(returnModel, p);
        JDatePickerImpl returnDatePicker = new JDatePickerImpl(returnDatePanel, new DateLabelFormatter());

        JPanel returnTopPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 20, 15));
        returnTopPanel.setOpaque(false);
        returnTopPanel.add(createLabel("Return Date: "));
        returnTopPanel.add(returnDatePicker);
        returnPanel.add(returnTopPanel, BorderLayout.NORTH);

        String[] columns = { "Borrow ID", "Book ID", "Name", "IC", "Phone", "Borrow Date" };
        returnTableModel = new DefaultTableModel(columns, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable returnTable = new JTable(returnTableModel);
        styleTable(returnTable); // This now includes the Code B lock features
        returnTable.setBackground(Color.WHITE);
        JScrollPane returnScroll = new JScrollPane(returnTable);
        returnScroll.getViewport().setBackground(Color.WHITE);
        returnScroll.setBorder(BorderFactory.createTitledBorder("Select Record to Return"));
        returnPanel.add(returnScroll, BorderLayout.CENTER);

        JButton returnButton = createStyledButton("Return Book & Receipt", 200, 45);
        returnButton.addActionListener(e -> {
            int row = returnTable.getSelectedRow();
            if (row == -1) {
                showStyledMessage("Please select a record!", "Selection Error", JOptionPane.WARNING_MESSAGE);
                return;
            }
            Date rDate = (Date) returnDatePicker.getModel().getValue();
            if (rDate == null) {
                showStyledMessage("Please select return date!", "Date Error", JOptionPane.WARNING_MESSAGE);
                return;
            }

            String bID = (String) returnTableModel.getValueAt(row, 0);
            String bookID = (String) returnTableModel.getValueAt(row, 1);
            String name = (String) returnTableModel.getValueAt(row, 2);
            String bDateStr = (String) returnTableModel.getValueAt(row, 5);

            long lateDays = calculateLateDays(bDateStr, rDate);
            double fees = lateDays * 1.0;

            // Calls the new Print-enabled Receipt
            printReceipt(bID, bookID, name, bDateStr, rDate, lateDays, fees);
            
            Books.updateBookQuantity(bookID, +1);
            removeBorrowRecordFromFile(bID);
            loadBorrowList();
            loadBorrowListToReturnTable(returnTableModel);
            showStyledMessage("Returned Successfully!\nLate Fee: RM" + String.format("%.2f", fees), "Success", JOptionPane.INFORMATION_MESSAGE);
        });

        JPanel returnButtonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 20, 10));
        returnButtonPanel.setOpaque(false);
        returnButtonPanel.add(returnButton);
        returnPanel.add(returnButtonPanel, BorderLayout.SOUTH);
    }

    // --- INTEGRATED LOGIC ENHANCEMENTS (From Code B) ---

    private void styleTable(JTable table) {
        table.setRowHeight(35);
        table.setSelectionBackground(new Color(235, 225, 225));
        
        // Added from Code B logic
        table.getTableHeader().setReorderingAllowed(false);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        JTableHeader header = table.getTableHeader();
        header.setBackground(THEME_COLOR); header.setForeground(Color.WHITE);
        header.setPreferredSize(new Dimension(0, 35));
    }

    private String generateBorrowID() {
        int count = 1;
        File file = new File("src/data/BorrowList.txt");
        
        // Logic from Code B: Safety Check
        if (file.exists()) {
            try (BufferedReader br = new BufferedReader(new FileReader(file))) {
                while (br.readLine() != null) count++;
            } catch (IOException ignored) {}
        }
        return String.format("BR%03d", count);
    }

    private void printReceipt(String bID, String bookID, String name, String bDate, Date rDate, long late, double fee) {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
        String receiptText = "========= LIBRARY RECEIPT =========\n" +
                "Borrow ID   : " + bID + "\nBook ID     : " + bookID + "\nName        : " + name +
                "\nBorrow Date : " + bDate + "\nReturn Date : " + sdf.format(rDate) +
                "\n----------------------------------\n" +
                "Late Days   : " + late + "\nLate Fee    : RM " + String.format("%.2f", fee) +
                "\n==================================";

        // Custom Dialog to keep your design while adding Code B's Printer functionality
        JDialog dialog = new JDialog(this, "Return Receipt", true);
        dialog.setSize(400, 450);
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(new BorderLayout());

        JTextArea area = new JTextArea(receiptText);
        area.setFont(new Font("Monospaced", Font.PLAIN, 12));
        area.setEditable(false);
        area.setBorder(new EmptyBorder(10,10,10,10));

        // Logic from Code B: Hardware Printing
        JButton printButton = createStyledButton("Print Receipt", 150, 40);
        printButton.addActionListener(e -> {
            try {
                PrinterJob job = PrinterJob.getPrinterJob();
                job.setJobName("Library Receipt " + bID);
                job.setPrintable(area.getPrintable(null, null));
                if (job.printDialog()) job.print();
            } catch (Exception ex) {
                showStyledMessage("Printing Failed!", "Hardware Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        JButton closeButton = createStyledButton("Close", 100, 40);
        closeButton.addActionListener(e -> dialog.dispose());

        JPanel bp = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        bp.add(printButton);
        bp.add(closeButton);

        dialog.add(new JScrollPane(area), BorderLayout.CENTER);
        dialog.add(bp, BorderLayout.SOUTH);
        dialog.setVisible(true);
    }

    // --- REMAINING HELPER METHODS (Code A) ---

    private void showStyledMessage(String message, String title, int type) {
        UIManager.put("OptionPane.background", Color.WHITE);
        UIManager.put("Panel.background", Color.WHITE);
        UIManager.put("OptionPane.messageFont", new Font("sans-serif", Font.BOLD, 14));
        UIManager.put("OptionPane.messageForeground", THEME_COLOR);

        JButton okButton = new JButton("OK") {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(getBackground());
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 15, 15);
                super.paintComponent(g2); g2.dispose();
            }
        };
        okButton.setFont(new Font("sans-serif", Font.BOLD, 13));
        okButton.setPreferredSize(new Dimension(90, 35));
        okButton.setBackground(THEME_COLOR);
        okButton.setForeground(Color.WHITE);
        okButton.setFocusable(false);
        okButton.setContentAreaFilled(false);
        okButton.setBorder(BorderFactory.createEmptyBorder());

        okButton.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) { okButton.setBackground(HOVER_COLOR); okButton.setCursor(new Cursor(Cursor.HAND_CURSOR)); }
            public void mouseExited(MouseEvent e) { okButton.setBackground(THEME_COLOR); okButton.setCursor(new Cursor(Cursor.DEFAULT_CURSOR)); }
        });

        okButton.addActionListener(e -> {
            Window w = SwingUtilities.getWindowAncestor(okButton);
            if (w != null) w.dispose();
        });

        JOptionPane.showOptionDialog(this, message, title, JOptionPane.DEFAULT_OPTION, type, null, new Object[]{okButton}, okButton);
    }

    private void switchTab(String tabName) {
        cardLayout.show(contentCards, tabName);
        boolean isBorrow = tabName.equals("BORROW");
        navBorrowBtn.setBackground(isBorrow ? Color.WHITE : THEME_COLOR);
        navBorrowBtn.setForeground(isBorrow ? THEME_COLOR : Color.WHITE);
        navReturnBtn.setBackground(!isBorrow ? Color.WHITE : THEME_COLOR);
        navReturnBtn.setForeground(!isBorrow ? THEME_COLOR : Color.WHITE);
        if (!isBorrow) loadBorrowListToReturnTable(returnTableModel);
    }

    private void addBorrowRecord() {
        if (bookComboBox.getSelectedItem() == null) {
            showStyledMessage("Please select a book!", "Selection Error", JOptionPane.WARNING_MESSAGE);
            return;
        }
        String borrowID = generateBorrowID();
        String bookID = ((String) bookComboBox.getSelectedItem()).split(" - ")[0];
        String name = borrowerNameField.getText().trim();
        String ic = icField.getText().trim();
        String phone = phoneNumberField.getText().trim();
        Date sDate = (Date) datePicker.getModel().getValue();

        if (name.isEmpty() || ic.isEmpty() || phone.isEmpty() || sDate == null) {
            showStyledMessage("Please fill all fields!", "Missing Info", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String dateStr = new SimpleDateFormat("yyyy-MM-dd").format(sDate);
        try (BufferedWriter bw = new BufferedWriter(new FileWriter("src/data/BorrowList.txt", true))) {
            bw.write(borrowID + "," + bookID + "," + name + "," + ic + "," + phone + "," + dateStr);
            bw.newLine();
            Books.updateBookQuantity(bookID, -1);
            loadBooksToCombo();
            loadBorrowList();
            showStyledMessage("Borrow record added successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
            clearFields();
        } catch (IOException e) {
            showStyledMessage("Error saving record.", "File Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void loadBooksToCombo() {
        bookComboBox.removeAllItems();
        List<Books> books = Books.loadBooksFromFile();
        for (Books b : books) {
            if (b.getQuantity() > 0) bookComboBox.addItem(b.getBookID() + " - " + b.getTitle());
        }
    }

    private void loadBorrowList() {
        tableModel.setRowCount(0);
        try (BufferedReader br = new BufferedReader(new FileReader("src/data/BorrowList.txt"))) {
            String line;
            while ((line = br.readLine()) != null) tableModel.addRow(line.split(","));
        } catch (IOException e) { System.out.println("Borrow list not found."); }
    }

    private void loadBorrowListToReturnTable(DefaultTableModel model) {
        model.setRowCount(0);
        try (BufferedReader br = new BufferedReader(new FileReader("src/data/BorrowList.txt"))) {
            String line;
            while ((line = br.readLine()) != null) model.addRow(line.split(","));
        } catch (IOException ignored) {}
    }

    private long calculateLateDays(String bDateStr, Date rDate) {
        LocalDate borrowDate = LocalDate.parse(bDateStr);
        LocalDate returnDate = rDate.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
        long diff = ChronoUnit.DAYS.between(borrowDate, returnDate);
        return Math.max(diff - 7, 0);
    }

    private void removeBorrowRecordFromFile(String bID) {
        File inputFile = new File("src/data/BorrowList.txt");
        File tempFile = new File("src/data/Temp.txt");
        try (BufferedReader reader = new BufferedReader(new FileReader(inputFile));
             BufferedWriter writer = new BufferedWriter(new FileWriter(tempFile))) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (!line.startsWith(bID + ",")) { writer.write(line); writer.newLine(); }
            }
        } catch (IOException e) { e.printStackTrace(); }
        inputFile.delete();
        tempFile.renameTo(inputFile);
    }

    private void clearFields() {
        if(bookTitleField != null) bookTitleField.setText("");
        borrowerNameField.setText(""); icField.setText(""); phoneNumberField.setText("");
        datePicker.getModel().setValue(null);
    }

    private JLabel createLabel(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(LABEL_FONT); lbl.setForeground(THEME_COLOR);
        return lbl;
    }

    private JTextField createFormInput(JPanel panel, String label, int row, GridBagConstraints gbc, boolean editable) {
        gbc.gridx = 0; gbc.gridy = row;
        panel.add(createLabel(label), gbc);
        gbc.gridx = 1;
        RoundedTextField field = new RoundedTextField(15);
        field.setEditable(editable);
        if (!editable) field.setBackground(new Color(240, 240, 240));
        panel.add(field, gbc);
        return field;
    }

    private JButton createNavButton(String text, boolean active) {
        JButton btn = new JButton(text);
        btn.setPreferredSize(new Dimension(120, 35));
        btn.setFocusPainted(false);
        btn.setBorder(BorderFactory.createLineBorder(Color.WHITE, 2));
        btn.setBackground(active ? Color.WHITE : THEME_COLOR);
        btn.setForeground(active ? THEME_COLOR : Color.WHITE);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return btn;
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
        btn.setContentAreaFilled(false); btn.setBorderPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return btn;
    }

    private static class RoundedTextField extends JTextField {
        public RoundedTextField(int cols) { super(cols); setOpaque(false); setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10)); }
        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(getBackground()); g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 15, 15);
            g2.setColor(new Color(210, 210, 210)); g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 15, 15);
            super.paintComponent(g); g2.dispose();
        }
    }
}