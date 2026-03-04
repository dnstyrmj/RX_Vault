import javax.swing.*;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import javax.imageio.ImageIO;

/**
 * RxLogbookPanel is a JPanel for the RxVault system that displays and manages the RxLogbook (sales log).
 * <p>
 * This panel allows users to log new sales, displays the sales log in a table,
 * and provides a form for logging transactions. It features a background image for UI enhancement.
 * </p>
 */
public class RxLogbookPanel extends JPanel {

    /** Table for displaying sales log entries. */
    private JTable logTable;
    /** Table model for the sales log table. */
    private DefaultTableModel tableModel;
    /** Background image for the panel. */
    private BufferedImage backgroundImage;
    /** Text field for entering the sold medicine ID. */
    private JTextField medIdSoldField;
    /** Text field for entering the quantity sold. */
    private JTextField quantitySoldField;
    /** Text field for entering the date and time of sale. */
    private JTextField dateTimeField;

    /**
     * Constructs the RxLogbookPanel, loads data, and sets up UI components.
     */
    public RxLogbookPanel() {
        // Load background image
        try {
            backgroundImage = ImageIO.read(new File("resources/bg.jpg"));
        } catch (IOException e) {
            System.out.println("Background image not found.");
            e.printStackTrace();
        }

        // Load sales log and inventory data from file
        PharmacyData.loadSalesLogFromFile();
        PharmacyData.loadInventoryFromFile();

        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Setup the sales log table and wrap it in a scroll pane
        setupLogTable();
        JScrollPane tableScrollPane = new JScrollPane(logTable);
        tableScrollPane.setOpaque(false);
        tableScrollPane.getViewport().setOpaque(false);

        // Table container panel with white opaque background to improve readability
        JPanel tablePanel = new JPanel(new BorderLayout());
        tablePanel.setBackground(new Color(255, 255, 255, 255));
        tablePanel.add(tableScrollPane, BorderLayout.CENTER);
        tablePanel.setOpaque(true);

        // ===== LOG SALE FORM =====
        JPanel logSalePanel = createFormPanel("Log New Sale", new Color(235, 250, 250, 170));
        logSalePanel.setLayout(new GridBagLayout());
        GridBagConstraints gbcLabel = createGbcLabel();
        GridBagConstraints gbcField = createGbcField();
        int row = 0;

        // Med ID Sold label and field
        gbcLabel.gridy = row; gbcLabel.gridx = 0;
        gbcField.gridy = row; gbcField.gridx = 1;
        medIdSoldField = createStyledTextField(30, 35);
        logSalePanel.add(createStyledLabel("Med ID Sold:"), gbcLabel);
        logSalePanel.add(medIdSoldField, gbcField);

        // Quantity Sold label and field
        row++;
        gbcLabel.gridy = row; gbcField.gridy = row;
        quantitySoldField = createStyledTextField(30, 35);
        logSalePanel.add(createStyledLabel("Quantity Sold:"), gbcLabel);
        logSalePanel.add(quantitySoldField, gbcField);

        // Date & Time label and field
        row++;
        gbcLabel.gridy = row; gbcField.gridy = row;
        dateTimeField = createStyledTextField(30, 35);
        dateTimeField.setText(getCurrentDateTime());
        logSalePanel.add(createStyledLabel("Date & Time (auto/edit):"), gbcLabel);
        logSalePanel.add(dateTimeField, gbcField);

        // Log Sale button
        row++;
        GridBagConstraints gbcButton = new GridBagConstraints();
        gbcButton.insets = new Insets(10, 6, 10, 6);
        gbcButton.fill = GridBagConstraints.HORIZONTAL;
        gbcButton.gridx = 0;
        gbcButton.gridy = row;
        gbcButton.gridwidth = 2;
        JButton logSaleButton = createStyledButton("Log Sale");
        logSalePanel.add(logSaleButton, gbcButton);

        logSalePanel.setOpaque(true);

        // Add table panel and form panel to main RxLogbookPanel
        add(tablePanel, BorderLayout.CENTER);
        add(logSalePanel, BorderLayout.SOUTH);

        // Set action listener for log sale button to handle user interaction
        logSaleButton.addActionListener(e -> processLogSale());

        // Load and display current sales log data in the table
        refreshSalesLogTable();
    }

    /**
     * Sets up the sales log table and configures its appearance.
     */
    private void setupLogTable() {
        tableModel = new DefaultTableModel(PharmacyData.getSalesLogColumnNames(), 0) {
            public boolean isCellEditable(int row, int column) { return false; }
        };
        logTable = new JTable(tableModel);
        logTable.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        logTable.setRowHeight(22);
        logTable.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 14));
        logTable.getTableHeader().setBackground(new Color(204, 229, 255));
    }

    /**
     * Creates a styled form panel with a title and background color.
     *
     * @param title   The title for the border.
     * @param bgColor The background color.
     * @return The configured JPanel.
     */
    private JPanel createFormPanel(String title, Color bgColor) {
        JPanel panel = new JPanel(new GridBagLayout());
        TitledBorder border = BorderFactory.createTitledBorder(title);
        border.setTitleFont(new Font("Segoe UI", Font.BOLD, 14));
        panel.setBorder(border);
        panel.setBackground(bgColor);
        return panel;
    }

    /**
     * Creates GridBagConstraints for form labels.
     *
     * @return A pre-configured GridBagConstraints for label positioning.
     */
    private GridBagConstraints createGbcLabel() {
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 6, 6, 6);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.NONE;
        gbc.weightx = 0;
        gbc.gridx = 0;
        return gbc;
    }

    /**
     * Creates GridBagConstraints for form input fields.
     *
     * @return A pre-configured GridBagConstraints for field positioning.
     */
    private GridBagConstraints createGbcField() {
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 6, 6, 6);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        gbc.gridx = 1;
        return gbc;
    }

    /**
     * Creates a styled JButton for use in the form.
     *
     * @param text The button label.
     * @return The configured JButton.
     */
    private JButton createStyledButton(String text) {
        JButton button = new JButton(text);
        button.setFont(new Font("Segoe UI", Font.BOLD, 13));
        button.setFocusPainted(false);
        button.setBackground(new Color(0, 123, 167));
        button.setForeground(Color.WHITE);
        button.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15));
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return button;
    }

    /**
     * Creates a styled JTextField for form input.
     *
     * @param widthPx  Preferred width in pixels.
     * @param heightPx Preferred height in pixels.
     * @return The configured JTextField.
     */
    private JTextField createStyledTextField(int widthPx, int heightPx) {
        JTextField field = new JTextField() {
            @Override
            public Dimension getPreferredSize() {
                return new Dimension(widthPx, heightPx);
            }
        };
        field.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        field.setMargin(new Insets(5, 5, 5, 5));
        return field;
    }

    /**
     * Creates a styled JLabel for form labels.
     *
     * @param text The label text.
     * @return The configured JLabel.
     */
    private JLabel createStyledLabel(String text) {
        JLabel label = new JLabel(text);
        label.setForeground(new Color(30, 30, 30));
        label.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        label.setPreferredSize(new Dimension(130, 20));
        return label;
    }

    /**
     * Refreshes the sales log table with the latest data from PharmacyData.
     */
    public void refreshSalesLogTable() {
        PharmacyData.loadSalesLogFromFile();
        tableModel.setRowCount(0);
        for (Object[] row : PharmacyData.getSalesLogForTable()) {
            tableModel.addRow(row);
        }
    }

    /**
     * Processes the Log Sale action:
     * - Validates input,
     * - Logs the sale using PharmacyData,
     * - Updates the table and resets fields if successful.
     */
    private void processLogSale() {
        try {
            int medId = Integer.parseInt(medIdSoldField.getText().trim());
            int qtySold = Integer.parseInt(quantitySoldField.getText().trim());
            String dateTime = dateTimeField.getText().trim();

            if (qtySold <= 0) {
                JOptionPane.showMessageDialog(SwingUtilities.getWindowAncestor(this), "Quantity must be a positive number.", "Input Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            if (dateTime.isEmpty()) {
                JOptionPane.showMessageDialog(SwingUtilities.getWindowAncestor(this), "Date & Time cannot be empty.", "Input Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            // Optionally validate datetime format
            DateTimeFormatter dtf = DateTimeFormatter.ofPattern("yyyy-MM-dd,HH:mm:ss");
            try {
                LocalDateTime.parse(dateTime.replace(' ', ','), dtf);
            } catch (Exception e) {
                JOptionPane.showMessageDialog(SwingUtilities.getWindowAncestor(this), "Date & Time must be in format yyyy-MM-dd,HH:mm:ss or use auto-filled.", "Input Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            String result = PharmacyData.logSaleTransaction(medId, qtySold, dateTime.replace(' ', ','));
            JOptionPane.showMessageDialog(SwingUtilities.getWindowAncestor(this), result, "Log Sale", JOptionPane.INFORMATION_MESSAGE);

            if (result.toLowerCase().contains("success")) {
                refreshSalesLogTable();
                medIdSoldField.setText("");
                quantitySoldField.setText("");
                dateTimeField.setText(getCurrentDateTime());
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(SwingUtilities.getWindowAncestor(this), "Invalid input.", "Input Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    /**
     * Gets the current date and time in yyyy-MM-dd,HH:mm:ss format.
     *
     * @return The formatted current date and time string.
     */
    private String getCurrentDateTime() {
        DateTimeFormatter dtf = DateTimeFormatter.ofPattern("yyyy-MM-dd,HH:mm:ss");
        return LocalDateTime.now().format(dtf);
    }

    /**
     * Paints the background image on the panel, if available.
     *
     * @param g The Graphics object for painting.
     */
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        if (backgroundImage != null) {
            g.drawImage(backgroundImage, 0, 0, getWidth(), getHeight(), this);
        }
    }
}