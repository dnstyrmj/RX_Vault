import javax.swing.*;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import javax.imageio.ImageIO;

/**
 * InventoryPanel is a JPanel for managing and displaying the pharmacy inventory
 * in the RxVault system. It provides forms for adding new medicines, updating
 * existing stock, removing medicines, and a table to display current inventory.
 * <p>
 * Expiry dates are color-coded: red for expired, yellow for near expiry, and normal otherwise.
 * </p>
 */
public class InventoryPanel extends JPanel {

    /** Table for displaying inventory data. */
    private JTable inventoryTable;
    /** Table model for inventory data. */
    private DefaultTableModel tableModel;
    /** Background image for the panel. */
    private BufferedImage backgroundImage;
    /** Text field for entering a new medicine ID. */
    private JTextField medIdField;
    /** Text field for entering a new medicine name. */
    private JTextField medNameField;
    /** Text field for entering a new medicine quantity. */
    private JTextField quantityField;
    /** Text field for entering a new medicine expiration date. */
    private JTextField expDateField;
    /** Text field for entering the medicine ID to update. */
    private JTextField updateMedIdField;
    /** Text field for entering the quantity to add to existing stock. */
    private JTextField updateQuantityField;
    /** Text field for entering the medicine ID to remove. */
    private JTextField removeMedIdField;

    /**
     * Constructs the InventoryPanel, loads data, and sets up UI components
     * including forms for add/update/remove and inventory display table.
     */
    public InventoryPanel() {
        // Load background image
        try {
            backgroundImage = ImageIO.read(new File("resources/bg.jpg"));
        } catch (IOException e) {
            System.out.println("Background image not found.");
            e.printStackTrace();
        }

        // Load inventory data from file through PharmacyData class (assumed external)
        PharmacyData.loadInventoryFromFile();

        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Setup inventory table and wrap it in a scroll pane
        setupInventoryTable();
        JScrollPane tableScrollPane = new JScrollPane(inventoryTable);
        tableScrollPane.setOpaque(false);
        tableScrollPane.getViewport().setOpaque(false);

        // Panel to hold three forms: Add New, Update Existing, Remove
        JPanel inputFormsPanel = new JPanel(new GridLayout(1, 3, 10, 0));
        inputFormsPanel.setOpaque(false);
        inputFormsPanel.setBorder(BorderFactory.createEmptyBorder(10, 0, 0, 0));

        // ===== ADD NEW MEDICINE FORM =====
        JPanel addNewPanel = createFormPanel("Add New Medicine", new Color(235, 250, 250, 170));
        addNewPanel.setLayout(new GridBagLayout());
        GridBagConstraints gbcLabel = createGbcLabel();
        GridBagConstraints gbcField = createGbcField();
        int row = 0;

        // Med ID input label and field
        gbcLabel.gridy = row; gbcLabel.gridx = 0;
        gbcField.gridy = row; gbcField.gridx = 1;
        medIdField = createStyledTextField(30, 35);
        addNewPanel.add(createStyledLabel("Med ID:"), gbcLabel);
        addNewPanel.add(medIdField, gbcField);

        // Name input label and field
        row++;
        gbcLabel.gridy = row; gbcField.gridy = row;
        medNameField = createStyledTextField(30, 40);
        addNewPanel.add(createStyledLabel("Name:"), gbcLabel);
        addNewPanel.add(medNameField, gbcField);

        // Quantity input label and field
        row++;
        gbcLabel.gridy = row; gbcField.gridy = row;
        quantityField = createStyledTextField(30, 35);
        addNewPanel.add(createStyledLabel("Quantity:"), gbcLabel);
        addNewPanel.add(quantityField, gbcField);

        // Expiration date input label and field
        row++;
        gbcLabel.gridy = row; gbcField.gridy = row;
        expDateField = createStyledTextField(30, 35);
        addNewPanel.add(createStyledLabel("Exp Date (y-m-d):"), gbcLabel);
        addNewPanel.add(expDateField, gbcField);

        // Add button to submit new medicine form
        row++;
        GridBagConstraints gbcButton = new GridBagConstraints();
        gbcButton.insets = new Insets(6, 6, 6, 6);
        gbcButton.fill = GridBagConstraints.HORIZONTAL;
        gbcButton.gridx = 0;
        gbcButton.gridy = row;
        gbcButton.gridwidth = 2;
        JButton addNewButton = createStyledButton("Add New Medicine");
        addNewPanel.add(addNewButton, gbcButton);

        // ===== UPDATE EXISTING STOCK FORM =====
        JPanel updateExistingPanel = createFormPanel("Add to Existing Stock", new Color(235, 250, 250, 170));
        updateExistingPanel.setLayout(new GridBagLayout());
        row = 0;
        gbcLabel.gridy = row; gbcField.gridy = row;
        updateMedIdField = createStyledTextField(30, 35);
        updateExistingPanel.add(createStyledLabel("Med ID to Update:"), gbcLabel);
        updateExistingPanel.add(updateMedIdField, gbcField);

        // Quantity to add label and field
        row++;
        gbcLabel.gridy = row; gbcField.gridy = row;
        updateQuantityField = createStyledTextField(30, 35);
        updateExistingPanel.add(createStyledLabel("Quantity to Add:"), gbcLabel);
        updateExistingPanel.add(updateQuantityField, gbcField);

        // Button to submit stock update
        row++;
        gbcButton = new GridBagConstraints();
        gbcButton.insets = new Insets(6, 6, 6, 6);
        gbcButton.fill = GridBagConstraints.HORIZONTAL;
        gbcButton.gridx = 0;
        gbcButton.gridy = row;
        gbcButton.gridwidth = 2;
        JButton updateStockButton = createStyledButton("Add to Stock");
        updateExistingPanel.add(updateStockButton, gbcButton);

        // ===== REMOVE MEDICINE FORM =====
        JPanel removePanel = createFormPanel("Remove Medicine", new Color(235, 250, 250, 170));
        removePanel.setLayout(new GridBagLayout());
        row = 0;
        gbcLabel.gridy = row; gbcField.gridy = row;
        removeMedIdField = createStyledTextField(30, 35);
        removePanel.add(createStyledLabel("Med ID to Remove:"), gbcLabel);
        removePanel.add(removeMedIdField, gbcField);

        // Button to submit removal request
        row++;
        gbcButton = new GridBagConstraints();
        gbcButton.insets = new Insets(6, 6, 6, 6);
        gbcButton.fill = GridBagConstraints.HORIZONTAL;
        gbcButton.gridx = 0;
        gbcButton.gridy = row;
        gbcButton.gridwidth = 2;
        JButton removeButton = createStyledButton("Remove Medicine");
        removePanel.add(removeButton, gbcButton);

        // Set transparent-ish background for all input form panels
        Color bgColor = new Color(235, 250, 250, 170);
        addNewPanel.setBackground(bgColor);
        updateExistingPanel.setBackground(bgColor);
        removePanel.setBackground(bgColor);
        addNewPanel.setOpaque(true);
        updateExistingPanel.setOpaque(true);
        removePanel.setOpaque(true);

        // Add all three forms to the container panel with grid layout
        inputFormsPanel.add(addNewPanel);
        inputFormsPanel.add(updateExistingPanel);
        inputFormsPanel.add(removePanel);

        // Table container panel with white opaque background to improve readability
        JPanel tablePanel = new JPanel(new BorderLayout());
        tablePanel.setBackground(new Color(255, 255, 255, 255));
        tablePanel.add(tableScrollPane, BorderLayout.CENTER);
        tablePanel.setOpaque(true);

        // Add table panel and input forms panel to main InventoryPanel
        add(tablePanel, BorderLayout.CENTER);
        add(inputFormsPanel, BorderLayout.SOUTH);

        // Set action listeners for buttons to handle user interaction
        addNewButton.addActionListener(e -> processAddNewMedicine());
        updateStockButton.addActionListener(e -> processUpdateExistingMedicine());
        removeButton.addActionListener(e -> processRemoveMedicine());

        // Load and display current inventory data in the table
        refreshInventoryTable();
    }

    /**
     * Sets up the inventory table and configures its appearance, including column renderers.
     */
    private void setupInventoryTable() {
        tableModel = new DefaultTableModel(PharmacyData.getInventoryColumnNames(), 0) {
            public boolean isCellEditable(int row, int column) { return false; }
        };
        inventoryTable = new JTable(tableModel);
        inventoryTable.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        inventoryTable.setRowHeight(22);
        inventoryTable.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 14));
        inventoryTable.getTableHeader().setBackground(new Color(204, 229, 255));
        // Set custom cell renderer for expiry date column (assumed to be index 3)
        inventoryTable.getColumnModel().getColumn(3).setCellRenderer(new ExpiryDateCellRenderer());
    }

    /**
     * Creates a styled input form panel with a title and background color.
     *
     * @param title   The panel title.
     * @param bgColor The panel background color.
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
     * @return The configured GridBagConstraints.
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
     * Creates GridBagConstraints for form fields.
     *
     * @return The configured GridBagConstraints.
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
        label.setPreferredSize(new Dimension(100, 20));
        return label;
    }

    /**
     * Refreshes the inventory table with the latest data from PharmacyData.
     */
    public void refreshInventoryTable() {
        tableModel.setRowCount(0);
        for (Object[] row : PharmacyData.getInventoryForTable()) {
            tableModel.addRow(row);
        }
    }

    /**
     * Handles the logic for adding a new medicine.
     * Validates input, shows messages, and refreshes table if successful.
     */
    private void processAddNewMedicine() {
        try {
            int medId = Integer.parseInt(medIdField.getText().trim());
            String name = medNameField.getText().trim();
            int qty = Integer.parseInt(quantityField.getText().trim());
            String expDate = expDateField.getText().trim();

            if (name.isEmpty() || expDate.isEmpty()) {
                JOptionPane.showMessageDialog(SwingUtilities.getWindowAncestor(this), "Name and Expiration Date cannot be empty.", "Input Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            if (qty <= 0) {
                JOptionPane.showMessageDialog(SwingUtilities.getWindowAncestor(this), "Quantity must be a positive number.", "Input Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
            try {
                LocalDate.parse(expDate, formatter);
            } catch (Exception e) {
                JOptionPane.showMessageDialog(SwingUtilities.getWindowAncestor(this), "Expiration Date must be in the format YYYY-MM-DD.", "Input Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            String result = PharmacyData.addNewMedicine(medId, name, qty, expDate);
            JOptionPane.showMessageDialog(SwingUtilities.getWindowAncestor(this), result, "Add New Medicine", JOptionPane.INFORMATION_MESSAGE);
            if (result.toLowerCase().contains("success")) {
                refreshInventoryTable();
                medIdField.setText("");
                medNameField.setText("");
                quantityField.setText("");
                expDateField.setText("");
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(SwingUtilities.getWindowAncestor(this), "Invalid input.", "Input Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    /**
     * Handles the logic for adding stock to an existing medicine.
     * Validates input, shows messages, and refreshes table if successful.
     */
    private void processUpdateExistingMedicine() {
        try {
            if (PharmacyData.isInventoryEmpty()) {
                JOptionPane.showMessageDialog(SwingUtilities.getWindowAncestor(this), "Inventory is empty. Cannot update stock.", "Operation Info", JOptionPane.INFORMATION_MESSAGE);
                return;
            }
            int medId = Integer.parseInt(updateMedIdField.getText().trim());
            int qtyToAdd = Integer.parseInt(updateQuantityField.getText().trim());

            if (qtyToAdd <= 0) {
                JOptionPane.showMessageDialog(SwingUtilities.getWindowAncestor(this), "Quantity to add must be a positive number.", "Input Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            String result = PharmacyData.addExistingMedicine(medId, qtyToAdd);
            JOptionPane.showMessageDialog(SwingUtilities.getWindowAncestor(this), result, "Update Stock", JOptionPane.INFORMATION_MESSAGE);
            if(result.toLowerCase().contains("success")) {
                refreshInventoryTable();
                updateMedIdField.setText("");
                updateQuantityField.setText("");
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(SwingUtilities.getWindowAncestor(this), "Invalid input.", "Input Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    /**
     * Handles the logic for removing a medicine.
     * Validates input, shows messages, and refreshes table if successful.
     */
    private void processRemoveMedicine() {
        try {
            if (PharmacyData.isInventoryEmpty()) {
                JOptionPane.showMessageDialog(SwingUtilities.getWindowAncestor(this), "Inventory is empty. Cannot remove medicine.", "Operation Info", JOptionPane.INFORMATION_MESSAGE);
                return;
            }
            int medId = Integer.parseInt(removeMedIdField.getText().trim());
            String result = PharmacyData.removeMedicine(medId);
            JOptionPane.showMessageDialog(SwingUtilities.getWindowAncestor(this), result, "Remove Medicine", JOptionPane.INFORMATION_MESSAGE);

            if(result.toLowerCase().contains("success")) {
                refreshInventoryTable();
                removeMedIdField.setText("");
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(SwingUtilities.getWindowAncestor(this), "Invalid input.", "Input Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    /**
     * Paints the background image on the panel, if available.
     *
     * @param g The Graphics object used for painting.
     */
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        if (backgroundImage != null) {
            g.drawImage(backgroundImage, 0, 0, getWidth(), getHeight(), this);
        }
    }

    /**
     * ExpiryDateCellRenderer colors the expiry date cell based on how close the expiration is.
     * Red for expired, yellow for near expiry (within 30 days), normal otherwise.
     */
    private static class ExpiryDateCellRenderer extends DefaultTableCellRenderer {
        private static final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                                                      boolean hasFocus, int row, int column) {
            Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);

            if (value != null) {
                try {
                    LocalDate expDate = LocalDate.parse(value.toString(), formatter);
                    LocalDate today = LocalDate.now();
                    long daysUntilExpiry = ChronoUnit.DAYS.between(today, expDate);

                    if (daysUntilExpiry < 0) {
                        c.setBackground(new Color(255, 102, 102)); // Light red for expired
                        c.setForeground(Color.BLACK);
                    } else if (daysUntilExpiry <= 30) {
                        c.setBackground(new Color(255, 255, 153)); // Light yellow for near expiry
                        c.setForeground(Color.BLACK);
                    } else {
                        c.setBackground(isSelected ? table.getSelectionBackground() : table.getBackground());
                        c.setForeground(isSelected ? table.getSelectionForeground() : table.getForeground());
                    }
                } catch (Exception e) {
                    c.setBackground(isSelected ? table.getSelectionBackground() : table.getBackground());
                    c.setForeground(isSelected ? table.getSelectionForeground() : table.getForeground());
                }
            }
            return c;
        }
    }
}