import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import javax.imageio.ImageIO;

/**
 * WelcomeFrameRx is the welcome window for the RxVault Pharmacy Inventory System.
 * <p>
 * This frame displays a welcome message and a "Start System" button,
 * with a custom background image. When the start button is clicked,
 * the main system window is launched.
 * </p>
 */
public class WelcomeFrameRx extends JFrame {

    /**
     * Constructs the welcome frame for RxVault.
     * Sets up the UI with a welcome label, background image, and start button.
     */
    public WelcomeFrameRx() {
        setTitle("RxVault - Pharmacy Inventory System");
        setSize(500, 300);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        setContentPane(new BackgroundPanel());
        setLayout(new BorderLayout());

        JLabel welcomeLabel = new JLabel(
                "<html><center>RxVault:<br>Pharmacy Inventory System</center></html>",
                JLabel.CENTER);
        welcomeLabel.setFont(new Font("Serif", Font.BOLD, 24));
        welcomeLabel.setForeground(Color.BLUE);
        add(welcomeLabel, BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 20));
        buttonPanel.setOpaque(false);

        JButton startButton = new JButton("Start System");
        startButton.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        startButton.setBackground(new Color(0, 153, 102));
        startButton.setForeground(Color.BLACK);
        startButton.setFocusPainted(false);
        startButton.setBorder(BorderFactory.createLineBorder(new Color(0, 102, 76), 2));

        startButton.setPreferredSize(new Dimension(150, 35));

        buttonPanel.add(startButton);
        add(buttonPanel, BorderLayout.SOUTH);

        // Open main frame on start
        startButton.addActionListener(e -> {
            SwingUtilities.invokeLater(() -> new MainFrameRx().setVisible(true));
            dispose();
        });
    }

    /**
     * BackgroundPanel is a JPanel that paints a background image for the welcome frame.
     */
    private static class BackgroundPanel extends JPanel {
        private BufferedImage backgroundImage;

        /**
         * Loads the background image from the resources directory.
         */
        public BackgroundPanel() {
            try {
                backgroundImage = ImageIO.read(new File("resources/bg.jpg"));
            } catch (IOException e) {
                System.out.println("Background image not found.");
                e.printStackTrace();
            }
            setLayout(new BorderLayout());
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
    }
}