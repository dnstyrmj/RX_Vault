import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import javax.swing.text.BadLocationException;
import javax.swing.text.StyledDocument;

/**
 * MainFrameRx is the main system window for the RxVault Pharmacy Management System.
 * <p>
 * This JFrame uses a CardLayout for switching between inventory and logbook panels,
 * and features a sidebar for navigation and a popup help menu for instructions, credits, and exiting the system.
 * </p>
 */
public class MainFrameRx extends JFrame {
    /** CardLayout for switching between content panels (inventory/logbook). */
    private CardLayout cardLayout;
    /** Main content panel that holds the different views. */
    private JPanel contentPanel;
    /** Popup menu for help, credits, and exit options. */
    private JPopupMenu helpMenu;

    /**
     * Constructs the main frame of the RxVault system.
     * Sets up the sidebar, main panels, and help popup menu.
     */
    public MainFrameRx() {
        setTitle("RxVault - Main System");
        setSize(900, 600);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);

        Font uiFont = new Font("Segoe UI", Font.PLAIN, 14);
        Color bgColor = new Color(240, 245, 250);
        Color buttonColor = new Color(220, 225, 235);
        Color borderColor = new Color(180, 190, 200);

        setLayout(new BorderLayout());

        // Sidebar setup
        JPanel sidebar = new JPanel();
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBackground(Color.WHITE);
        sidebar.setBorder(BorderFactory.createMatteBorder(0, 0, 0, 1, borderColor));

        // Sidebar buttons
        JButton inventoryBtn = createSidebarButton("resources/inventory.png", "Inventory");
        JButton logbookBtn = createSidebarButton("resources/logbook.png", "Logbook");
        JButton helpBtn = createSidebarButton("resources/help.png", "Help");

        sidebar.add(Box.createVerticalStrut(20));
        sidebar.add(inventoryBtn);
        sidebar.add(Box.createVerticalStrut(10));
        sidebar.add(logbookBtn);
        sidebar.add(Box.createVerticalGlue());
        sidebar.add(helpBtn);
        sidebar.add(Box.createVerticalStrut(10));

        // Help popup menu
        helpMenu = new JPopupMenu();

        JMenuItem instructionsItem = new JMenuItem("Instructions", loadScaledIcon("resources/instructions.png", 18, 18));
        JMenuItem creditsItem = new JMenuItem("Credits", loadScaledIcon("resources/credits.png", 18, 18));
        JMenuItem exitItem = new JMenuItem("Exit System", loadScaledIcon("resources/exit.png", 18, 18));

        instructionsItem.addActionListener(e -> showInstructionsDialog());
        creditsItem.addActionListener(e -> showCreditsDialog());
        exitItem.addActionListener(e -> System.exit(0));

        helpMenu.add(instructionsItem);
        helpMenu.add(creditsItem);
        helpMenu.add(exitItem);

        helpBtn.addActionListener(e -> helpMenu.show(helpBtn, helpBtn.getWidth(), 0));

        // Content panels using CardLayout
        cardLayout = new CardLayout();
        contentPanel = new JPanel(cardLayout);

        InventoryPanel inventoryPanel = new InventoryPanel();
        RxLogbookPanel rxLogbookPanel = new RxLogbookPanel();

        contentPanel.add(inventoryPanel, "Inventory");
        contentPanel.add(rxLogbookPanel, "Logbook");

        add(sidebar, BorderLayout.WEST);
        add(contentPanel, BorderLayout.CENTER);

        // Sidebar button actions for panel switching
        inventoryBtn.addActionListener(e -> {
            inventoryPanel.refreshInventoryTable();
            cardLayout.show(contentPanel, "Inventory");
        });
        logbookBtn.addActionListener(e -> {
            rxLogbookPanel.refreshSalesLogTable();
            cardLayout.show(contentPanel, "Logbook");
        });
    }

    /**
     * Creates a styled sidebar button with an icon and tooltip.
     *
     * @param iconPath The path to the icon image.
     * @param tooltip  The tooltip text for the button.
     * @return A configured JButton.
     */
    private JButton createSidebarButton(String iconPath, String tooltip) {
        ImageIcon icon = new ImageIcon(iconPath);
        Image img = icon.getImage().getScaledInstance(30, 30, Image.SCALE_SMOOTH);
        JButton button = new JButton(new ImageIcon(img));
        button.setToolTipText(tooltip);
        button.setFocusPainted(false);
        button.setContentAreaFilled(false);
        button.setBorderPainted(false);
        button.setAlignmentX(Component.CENTER_ALIGNMENT);
        return button;
    }

    /**
     * Loads and scales an icon from the given path.
     *
     * @param path   The image path.
     * @param width  Desired icon width.
     * @param height Desired icon height.
     * @return The scaled ImageIcon.
     */
    private ImageIcon loadScaledIcon(String path, int width, int height) {
        ImageIcon icon = new ImageIcon(path);
        Image img = icon.getImage().getScaledInstance(width, height, Image.SCALE_SMOOTH);
        return new ImageIcon(img);
    }

    /**
     * Shows a dialog with credits and project information.
     */
    private void showCreditsDialog() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(Color.WHITE);

        JTextPane creditsText = new JTextPane();
        creditsText.setEditable(false);
        creditsText.setBackground(Color.WHITE);
        creditsText.setFont(new Font("Segoe UI", Font.PLAIN, 14));

        StyledDocument doc = creditsText.getStyledDocument();

        try {
            doc.insertString(doc.getLength(), "💊 RxVault – Pharmacy Management System\n\n", null);

            doc.insertString(doc.getLength(), "👤 Developed by: ", null);
            ImageIcon devIcon = new ImageIcon("resources/credits.png");
            Image img = devIcon.getImage().getScaledInstance(16, 16, Image.SCALE_SMOOTH);
            devIcon = new ImageIcon(img);
            creditsText.setCaretPosition(doc.getLength());
            creditsText.insertIcon(devIcon);
            doc.insertString(doc.getLength(), " Density E. Remojo\n", null);

            doc.insertString(doc.getLength(), "📦 Version: 1.0\n", null);
            doc.insertString(doc.getLength(), "📅 Date: June 2025\n\n", null);

            doc.insertString(doc.getLength(), "🔎 Personal Information:\n", null);
            doc.insertString(doc.getLength(), " • Name: Density Exciomo Remojo\n", null);
            doc.insertString(doc.getLength(), " • Institution: Southern Luzon State University\n", null);
            doc.insertString(doc.getLength(), " • Course: Bachelor of Science in Computer Engineering\n", null);
            doc.insertString(doc.getLength(), " • Email: densityremojo@slsuedu.ph\n\n", null);

            doc.insertString(doc.getLength(), "🎯 Objectives:\n", null);
            doc.insertString(doc.getLength(), " • To create a user-friendly pharmacy inventory system.\n", null);
            doc.insertString(doc.getLength(), " • To efficiently log medicine sales and transactions.\n", null);
            doc.insertString(doc.getLength(), " • To support pharmacists with clear, real-time stock tracking.\n\n", null);

            doc.insertString(doc.getLength(), "🛠 Features:\n", null);
            doc.insertString(doc.getLength(), " • Add, update, and remove medicines from inventory.\n", null);
            doc.insertString(doc.getLength(), " • Log sales transactions with date and time.\n", null);
            doc.insertString(doc.getLength(), " • View sales log in a readable table format.\n\n", null);

            doc.insertString(doc.getLength(), "🙏 Acknowledgments:\n", null);
            doc.insertString(doc.getLength(), " • Special thanks to mentors, teachers, and colleagues who helped shape this project.\n", null);
            doc.insertString(doc.getLength(), " • Developed using Java and Swing framework.\n\n", null);

            doc.insertString(doc.getLength(), "© 2025 Density E. Remojo – All rights reserved.\n", null);

        } catch (BadLocationException e) {
            e.printStackTrace();
        }

        JScrollPane scrollPane = new JScrollPane(creditsText);
        scrollPane.setPreferredSize(new Dimension(450, 350));
        panel.add(scrollPane, BorderLayout.CENTER);

        JOptionPane.showMessageDialog(this, panel, "Credits", JOptionPane.INFORMATION_MESSAGE);
    }

    /**
     * Shows a dialog with instructions for using the system.
     */
    private void showInstructionsDialog() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(Color.WHITE);

        JTextPane instructions = new JTextPane();
        instructions.setEditable(false);
        instructions.setBackground(Color.WHITE);
        instructions.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        StyledDocument doc = instructions.getStyledDocument();

        try {
            doc.insertString(doc.getLength(), "RxVault - Instructions\n\n", null);

            doc.insertString(doc.getLength(), "Inventory Management ", null);
            ImageIcon invIcon = new ImageIcon("resources/inventory.png");
            Image img1 = invIcon.getImage().getScaledInstance(16, 16, Image.SCALE_SMOOTH);
            invIcon = new ImageIcon(img1);
            instructions.setCaretPosition(doc.getLength());
            instructions.insertIcon(invIcon);
            doc.insertString(doc.getLength(), " :\n RxVault Inventory\r\n"
                + " \r\n"
                + " ➕ Add New Medicine:\r\n"
                + " - Med ID: Unique number\r\n"
                + " - Name: Medicine name\r\n"
                + " - Quantity: Positive integer\r\n"
                + " - Expiry Date: yyyy-MM-dd\r\n"
                + " ➡ Click \"Add New Medicine\" to save.\r\n"
                + "\r\n"
                + " 🔁 Add to Existing Stock:\r\n"
                + " - Med ID must exist.\r\n"
                + " - Quantity must be positive.\r\n"
                + " ➡ Click \"Add to Stock\" to update.\r\n"
                + "\r\n"
                + " ❌ Remove Medicine:\r\n"
                + " - Enter the Med ID to delete.\r\n"
                + " ➡ Click \"Remove Medicine\".\r\n"
                + " ⚠ This cannot be undone!\r\n"
                + "\r\n"
                + "-Expired Date should be labeled (yyyy-mm-dd)\n"
                + "-YELLOW color for near expiracy, RED for expired.\r\n\n", null);

            doc.insertString(doc.getLength(), "RxLogbook ", null);
            ImageIcon logIcon = new ImageIcon("resources/logbook.png");
            Image img2 = logIcon.getImage().getScaledInstance(16, 16, Image.SCALE_SMOOTH);
            logIcon = new ImageIcon(img2);
            instructions.setCaretPosition(doc.getLength());
            instructions.insertIcon(logIcon);
            doc.insertString(doc.getLength(), " :\n"
                + "▶ Access the RxLogbook Panel\n"
                + "- Click the Logbook button on the sidebar to open the RxLogbook panel."
                + "\r\n\n"
                + "✅ Log a Sale Transaction\n"
                + "• Med ID: Enter the unique ID of the medicine being sold. Must exist in inventory.\n"
                + "• Quantity Sold: Positive integer, not exceeding available stock.\n"
                + "• Date & Time: Usually recorded automatically (format: YYYY-MM-DD HH:mm:ss).\n"
                + "\r\n"
                + "⚠ Validation Checks\n"
                + "• Med ID must exist in inventory.\n"
                + "• Ensure sufficient stock before logging.\n"
                + "• If insufficient stock, you will get an error message.\n"
                + "\r\n"
                + "➡ Automatic Inventory Update\n"
                + "• Inventory quantity is reduced automatically after sale logging.\n"
                + "• Keeps stock accurate in real-time.\n"
                + "\r\n"
                + "📄 Sales Log Table\n"
                + "• Displays all logged sales:\n"
                + "- Med_ID Sold\n"
                + "- Quantity Sold\n"
                + "- Date & Time of sale\n\n", null);

            doc.insertString(doc.getLength(), "Tips ", null);
            ImageIcon tipsIcon = new ImageIcon("resources/tips.png");
            Image img3 = tipsIcon.getImage().getScaledInstance(16, 16, Image.SCALE_SMOOTH);
            tipsIcon = new ImageIcon(img3);
            instructions.setCaretPosition(doc.getLength());
            instructions.insertIcon(tipsIcon);
            doc.insertString(doc.getLength(), " :\n• Changes are automatically saved.\n• Double-check Med IDs to avoid mistakes.\n\nThank you for using RxVault!", null);

        } catch (BadLocationException e) {
            e.printStackTrace();
        }

        JScrollPane scrollPane = new JScrollPane(instructions);
        scrollPane.setPreferredSize(new Dimension(450, 350));
        panel.add(scrollPane, BorderLayout.CENTER);

        JOptionPane.showMessageDialog(this, panel, "Instructions", JOptionPane.INFORMATION_MESSAGE);
    }
}