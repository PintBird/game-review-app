package lootbox;

import lootbox.ui.AuthFrame;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;

/**
 * Desktop entry point. FR1 only, so the app starts on the login/register screen.
 */
public final class App {

    private App() {
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ignored) {
                // The default look and feel still works.
            }
            new AuthFrame(new AuthService()).setVisible(true);
        });
    }
}
