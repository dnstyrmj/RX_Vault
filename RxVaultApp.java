import javax.swing.*;

/**
 * RxVaultApp is the entry point for the RxVault application.
 * <p>
 * This class sets the application's Look and Feel to Nimbus for a modern UI,
 * with a fallback to the system default Look and Feel if Nimbus is unavailable.
 * The main method launches the application's welcome screen on the Event Dispatch Thread.
 * </p>
 */
public class RxVaultApp {

    /**
     * The main method serves as the entry point for the RxVault application.
     * <ul>
     *   <li>Attempts to set the Nimbus Look and Feel for a modern UI appearance.</li>
     *   <li>If Nimbus is unavailable, falls back to the system default Look and Feel.</li>
     *   <li>Launches the application's welcome screen on the Event Dispatch Thread
     *       to ensure thread safety for Swing components.</li>
     * </ul>
     *
     * @param args the command line arguments (not used)
     */
    public static void main(String[] args) {
        // Attempt to set the Nimbus Look and Feel for modern UI appearance
        try {
            for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (Exception e) {
            // If Nimbus is unavailable, fall back to the system default Look and Feel
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ex) {
                ex.printStackTrace(); // Print error if fallback also fails
            }
        }

        // Launch the welcome screen safely on the Event Dispatch Thread
        SwingUtilities.invokeLater(() -> new WelcomeFrameRx().setVisible(true));
    }
}