package lootbox.ui;

import lootbox.AuthService;
import lootbox.User;

import javax.swing.Box;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTabbedPane;
import javax.swing.JTextField;
import javax.swing.WindowConstants;
import javax.swing.border.EmptyBorder;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;

/**
 * Minimal FR1 screen: log in or create an account.
 *
 * <p>Everything is handled by {@link AuthService}; this class only collects
 * input and shows the result.</p>
 */
public class AuthFrame extends JFrame {

    private static final Color ROSE = new Color(0xE4575E);
    private static final Color ERROR = new Color(0xB4232B);
    private static final Color SUCCESS = new Color(0x2E7D32);
    private static final Color BACKGROUND = new Color(0xFDF6F6);
    private static final Color MUTED = new Color(0x6B5B5B);

    private final AuthService auth;

    private final CardLayout cardLayout = new CardLayout();
    private final JPanel cards = new JPanel(cardLayout);
    private final JTabbedPane tabs = new JTabbedPane();

    private final JTextField loginUsername = new JTextField(20);
    private final JPasswordField loginPassword = new JPasswordField(20);
    private final JLabel loginStatus = statusLabel();
    private final JButton loginButton = new JButton("Log in");

    private final JTextField registerUsername = new JTextField(20);
    private final JPasswordField registerPassword = new JPasswordField(20);
    private final JPasswordField registerConfirm = new JPasswordField(20);
    private final JLabel registerStatus = statusLabel();
    private final JButton registerButton = new JButton("Create account");

    private final JLabel sessionLabel = new JLabel();
    private final JButton logoutButton = new JButton("Log out");

    public AuthFrame(AuthService auth) {
        super("LootBox");
        this.auth = auth;

        setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        setContentPane(buildContent());
        wireActions();
        pack();
        setMinimumSize(new Dimension(470, 430));
        setLocationRelativeTo(null);
    }

    private JComponent buildContent() {
        JPanel authCard = new JPanel(new BorderLayout());
        authCard.setBackground(BACKGROUND);
        authCard.add(header(), BorderLayout.NORTH);

        tabs.setBackground(BACKGROUND);
        tabs.addTab("Log in", form(
                fieldLabel("Username"), loginUsername,
                fieldLabel("Password"), loginPassword,
                loginButton, loginStatus));
        tabs.addTab("Create account", form(
                fieldLabel("Username"), registerUsername,
                fieldLabel("Password"), registerPassword,
                fieldLabel("Confirm password"), registerConfirm,
                registerButton, registerStatus));
        authCard.add(tabs, BorderLayout.CENTER);

        cards.setBackground(BACKGROUND);
        cards.add(authCard, "auth");
        cards.add(sessionCard(), "session");
        cardLayout.show(cards, "auth");
        return cards;
    }

    private JComponent header() {
        JLabel logo = new JLabel("LootBox");
        logo.setFont(new Font(Font.SERIF, Font.BOLD, 30));
        logo.setForeground(ROSE);
        logo.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel subtitle = new JLabel("Reviews, lists, and the games you love");
        subtitle.setFont(subtitle.getFont().deriveFont(Font.PLAIN, 12f));
        subtitle.setForeground(MUTED);
        subtitle.setAlignmentX(Component.CENTER_ALIGNMENT);

        JPanel header = new JPanel();
        header.setLayout(new javax.swing.BoxLayout(header, javax.swing.BoxLayout.Y_AXIS));
        header.setBackground(BACKGROUND);
        header.setBorder(new EmptyBorder(18, 0, 10, 0));
        header.add(logo);
        header.add(Box.createVerticalStrut(2));
        header.add(subtitle);
        return header;
    }

    private JComponent sessionCard() {
        sessionLabel.setFont(new Font(Font.SERIF, Font.BOLD, 24));
        sessionLabel.setForeground(new Color(0x2B2B2B));
        sessionLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel note = new JLabel("You are logged in.");
        note.setForeground(MUTED);
        note.setAlignmentX(Component.CENTER_ALIGNMENT);

        JPanel stack = new JPanel();
        stack.setLayout(new javax.swing.BoxLayout(stack, javax.swing.BoxLayout.Y_AXIS));
        stack.setBackground(BACKGROUND);
        stack.add(sessionLabel);
        stack.add(Box.createVerticalStrut(6));
        stack.add(note);
        stack.add(Box.createVerticalStrut(20));
        logoutButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        stack.add(logoutButton);

        JPanel center = new JPanel(new GridBagLayout());
        center.setBackground(BACKGROUND);
        center.add(stack);

        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(BACKGROUND);
        card.add(header(), BorderLayout.NORTH);
        card.add(center, BorderLayout.CENTER);
        return card;
    }

    private void wireActions() {
        loginButton.addActionListener(e -> doLogin());
        loginPassword.addActionListener(e -> doLogin());
        registerButton.addActionListener(e -> doRegister());
        registerConfirm.addActionListener(e -> doRegister());
        logoutButton.addActionListener(e -> doLogout());
    }

    private void doLogin() {
        String username = loginUsername.getText();
        String password = new String(loginPassword.getPassword());
        User user = auth.login(username, password);
        loginPassword.setText("");

        if (user == null) {
            setStatus(loginStatus, "Wrong username or password.", true);
            return;
        }

        setStatus(loginStatus, " ", false);
        sessionLabel.setText("Signed in as " + user.getUsername());
        cardLayout.show(cards, "session");
    }

    private void doRegister() {
        String username = registerUsername.getText();
        String password = new String(registerPassword.getPassword());
        String confirm = new String(registerConfirm.getPassword());

        if (!password.equals(confirm)) {
            setStatus(registerStatus, "Passwords do not match.", true);
            return;
        }

        String error = auth.register(username, password);
        if (error != null) {
            setStatus(registerStatus, error, true);
            return;
        }

        registerPassword.setText("");
        registerConfirm.setText("");
        setStatus(registerStatus, " ", false);

        loginUsername.setText(username.trim());
        tabs.setSelectedIndex(0);
        setStatus(loginStatus, "Account created. Log in to continue.", false);
        loginPassword.requestFocusInWindow();
    }

    private void doLogout() {
        auth.logout();
        loginPassword.setText("");
        cardLayout.show(cards, "auth");
        loginUsername.requestFocusInWindow();
    }

    private static JPanel form(JComponent... rows) {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(BACKGROUND);
        panel.setBorder(new EmptyBorder(18, 28, 18, 28));

        GridBagConstraints constraints = new GridBagConstraints();
        constraints.gridx = 0;
        constraints.weightx = 1;
        constraints.fill = GridBagConstraints.HORIZONTAL;
        constraints.anchor = GridBagConstraints.WEST;

        int row = 0;
        for (JComponent component : rows) {
            constraints.gridy = row++;
            constraints.insets = new Insets(0, 0, component instanceof JLabel ? 4 : 14, 0);
            panel.add(component, constraints);
        }

        constraints.gridy = row;
        constraints.weighty = 1;
        constraints.fill = GridBagConstraints.BOTH;
        constraints.insets = new Insets(0, 0, 0, 0);
        panel.add(Box.createGlue(), constraints);
        return panel;
    }

    private static JLabel fieldLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(label.getFont().deriveFont(Font.BOLD, 12f));
        return label;
    }

    private static JLabel statusLabel() {
        JLabel label = new JLabel(" ");
        label.setFont(label.getFont().deriveFont(Font.PLAIN, 12f));
        return label;
    }

    private static void setStatus(JLabel label, String text, boolean error) {
        label.setText(text);
        label.setForeground(error ? ERROR : SUCCESS);
    }
}
