package lootbox;

import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.RenderingHints;
import java.awt.Rectangle;
import java.awt.Shape;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;
import java.util.List;
import javax.swing.AbstractAction;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JMenu;
import javax.swing.JMenuItem;
import javax.swing.JPasswordField;
import javax.swing.JPanel;
import javax.swing.JPopupMenu;
import javax.swing.JScrollPane;
import javax.swing.JScrollBar;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.KeyStroke;
import javax.swing.ScrollPaneConstants;
import javax.swing.SwingConstants;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.plaf.basic.BasicScrollBarUI;

final class LootBoxUI extends JFrame {
    private static final Color CORAL = new Color(255, 91, 98);
    private static final Color SEARCH_BACKGROUND = new Color(241, 234, 243);
    private static final Color MAUVE = new Color(177, 154, 154);
    private static final Font SERIF = new Font(Font.SERIF, Font.PLAIN, 30);
    private static final int SCROLLBAR_WIDTH = 12;

    private final GameCatalog catalog;
    private final GameSearchService searchService;
    private final AuthService accounts;
    private final PlaceholderTextField searchField = new PlaceholderTextField("Search Video Game");
    private final JPanel content = new JPanel();
    private int nextReviewId = 1000;
    private int nextGuestId = 1000;
    private Game displayedGame;

    LootBoxUI(GameCatalog catalog, GameSearchService searchService) {
        this(catalog, searchService, new AuthService());
    }

    LootBoxUI(GameCatalog catalog, GameSearchService searchService, AuthService accounts) {
        super("LootBox");
        this.catalog = catalog;
        this.searchService = searchService;
        this.accounts = accounts;

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(380, 640));
        setSize(430, 850);
        setLocationRelativeTo(null);
        getContentPane().setBackground(Color.WHITE);
        setLayout(new BorderLayout());
        add(createHeader(), BorderLayout.NORTH);

        content.setBackground(Color.WHITE);
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        content.setBorder(BorderFactory.createEmptyBorder(18, 22, 30, 22));
        JScrollPane scrollPane = new JScrollPane(content);
        scrollPane.setBorder(null);
        scrollPane.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        JScrollBar verticalScrollBar = scrollPane.getVerticalScrollBar();
        verticalScrollBar.setUI(new RoundedScrollBarUI());
        verticalScrollBar.setOpaque(false);
        verticalScrollBar.setPreferredSize(new Dimension(SCROLLBAR_WIDTH, 0));
        verticalScrollBar.setUnitIncrement(18);
        add(scrollPane, BorderLayout.CENTER);

        searchField.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent event) { renderContent(); }
            @Override public void removeUpdate(DocumentEvent event) { renderContent(); }
            @Override public void changedUpdate(DocumentEvent event) { renderContent(); }
        });
        searchField.getInputMap().put(KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), "clearSearch");
        searchField.getActionMap().put("clearSearch", new AbstractAction() {
            @Override public void actionPerformed(ActionEvent event) { searchField.setText(""); }
        });
        renderContent();
    }

    private JPanel createHeader() {
        JPanel header = new JPanel();
        header.setBackground(Color.WHITE);
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
        header.setBorder(BorderFactory.createEmptyBorder(10, 10, 0, SCROLLBAR_WIDTH));

        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setBackground(Color.WHITE);
        topBar.setPreferredSize(new Dimension(400, 60));
        topBar.setMaximumSize(new Dimension(Integer.MAX_VALUE, 60));

        JButton menuButton = new JButton(new MenuIcon());
        menuButton.setToolTipText("Menu");
        menuButton.setBorderPainted(false);
        menuButton.setContentAreaFilled(false);
        menuButton.setFocusPainted(false);
        menuButton.addActionListener(event -> showMenu(menuButton));
        topBar.add(menuButton, BorderLayout.WEST);

        JLabel title = new JLabel("LootBox", new LightningIcon(CORAL), SwingConstants.CENTER);
        title.setFont(new Font(Font.SERIF, Font.PLAIN, 36));
        title.setForeground(CORAL);
        title.setIconTextGap(5);
        title.setToolTipText("Return to the landing page");
        title.setCursor(java.awt.Cursor.getPredefinedCursor(java.awt.Cursor.HAND_CURSOR));
        title.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override public void mouseClicked(java.awt.event.MouseEvent event) {
                searchField.setText("");
                renderContent();
            }
        });
        topBar.add(title, BorderLayout.CENTER);

        JButton avatar = new JButton(new AvatarIcon());
        avatar.setToolTipText("Profile");
        avatar.setBorderPainted(false);
        avatar.setContentAreaFilled(false);
        avatar.setFocusPainted(false);
        avatar.addActionListener(event -> showProfileMenu(avatar));
        topBar.add(avatar, BorderLayout.EAST);
        header.add(topBar);

        JPanel searchPill = new RoundedPanel(30, SEARCH_BACKGROUND);
        searchPill.setLayout(new BorderLayout(8, 0));
        searchPill.setBorder(BorderFactory.createEmptyBorder(0, 18, 0, 14));
        searchPill.setPreferredSize(new Dimension(400, 58));
        searchPill.setMaximumSize(new Dimension(Integer.MAX_VALUE, 58));

        searchField.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 15));
        searchField.setForeground(CORAL);
        searchField.setCaretColor(CORAL);
        searchField.setBorder(BorderFactory.createEmptyBorder());
        searchField.setOpaque(false);
        searchPill.add(searchField, BorderLayout.CENTER);

        JButton searchButton = new JButton(new SearchIcon(CORAL));
        searchButton.setToolTipText("Search games");
        searchButton.getAccessibleContext().setAccessibleName("Search games");
        searchButton.setBorderPainted(false);
        searchButton.setContentAreaFilled(false);
        searchButton.setFocusPainted(false);
        searchButton.addActionListener(event -> renderContent());
        searchPill.add(searchButton, BorderLayout.EAST);
        header.add(Box.createVerticalStrut(2));
        header.add(searchPill);
        header.add(Box.createVerticalStrut(8));
        return header;
    }

    private void showProfileMenu(Component anchor) {
        JPopupMenu menu = new JPopupMenu();
        User user = accounts.getCurrentUser();
        if (user == null) {
            JMenuItem signIn = new JMenuItem("Sign in");
            signIn.addActionListener(event -> showLoginDialog());
            menu.add(signIn);
            JMenuItem createAccount = new JMenuItem("Create account");
            createAccount.addActionListener(event -> showRegistrationDialog());
            menu.add(createAccount);
        } else {
            JMenuItem accountName = new JMenuItem("Signed in as " + user.getUsername());
            accountName.setEnabled(false);
            menu.add(accountName);
            JMenuItem signOut = new JMenuItem("Sign out");
            signOut.addActionListener(event -> {
                accounts.logout();
                if (displayedGame != null) {
                    renderGamePage(displayedGame);
                } else {
                    renderContent();
                }
            });
            menu.add(signOut);
        }
        menu.addSeparator();
        JMenuItem savedGames = new JMenuItem("Saved Games");
        savedGames.addActionListener(event -> {
            if (accounts.getCurrentUser() == null) {
                int result = javax.swing.JOptionPane.showConfirmDialog(this,
                        "Sign in to view your saved games.", "Sign in required",
                        javax.swing.JOptionPane.OK_CANCEL_OPTION, javax.swing.JOptionPane.INFORMATION_MESSAGE);
                if (result == javax.swing.JOptionPane.OK_OPTION) {
                    if (showLoginDialog()) {
                        renderSavedGames();
                    }
                }
                return;
            }
            renderSavedGames();
        });
        menu.add(savedGames);
        menu.show(anchor, 0, anchor.getHeight());
    }

    private boolean showLoginDialog() {
        JTextField usernameField = new JTextField();
        JPasswordField passwordField = new JPasswordField();
        JPanel form = new JPanel(new GridLayout(0, 1, 0, 6));
        form.add(new JLabel("Username"));
        form.add(usernameField);
        form.add(new JLabel("Password"));
        form.add(passwordField);
        int result = javax.swing.JOptionPane.showConfirmDialog(this, form,
                "Sign in", javax.swing.JOptionPane.OK_CANCEL_OPTION,
                javax.swing.JOptionPane.PLAIN_MESSAGE);
        if (result != javax.swing.JOptionPane.OK_OPTION) {
            return false;
        }

        User user = accounts.login(usernameField.getText().trim(),
                new String(passwordField.getPassword()));
        if (user == null) {
            javax.swing.JOptionPane.showMessageDialog(this, "Incorrect username or password.",
                    "Sign in failed", javax.swing.JOptionPane.WARNING_MESSAGE);
            return false;
        }
        try {
            accounts.loadSavedGames(user, catalog);
        } catch (java.io.IOException exception) {
            javax.swing.JOptionPane.showMessageDialog(this,
                    "Could not load saved games: " + exception.getMessage(),
                    "Saved games unavailable", javax.swing.JOptionPane.ERROR_MESSAGE);
        }
        if (displayedGame != null) {
            renderGamePage(displayedGame);
        }
        return true;
    }

    private void showRegistrationDialog() {
        JTextField usernameField = new JTextField();
        JTextField emailField = new JTextField();
        JPasswordField passwordField = new JPasswordField();
        JPanel form = new JPanel(new GridLayout(0, 1, 0, 6));
        form.add(new JLabel("Username"));
        form.add(usernameField);
        form.add(new JLabel("Email"));
        form.add(emailField);
        form.add(new JLabel("Password (8+ characters)"));
        form.add(passwordField);
        int result = javax.swing.JOptionPane.showConfirmDialog(this, form,
                "Create account", javax.swing.JOptionPane.OK_CANCEL_OPTION,
                javax.swing.JOptionPane.PLAIN_MESSAGE);
        if (result != javax.swing.JOptionPane.OK_OPTION) {
            return;
        }

        String error = accounts.register(usernameField.getText().trim(), emailField.getText().trim(),
                new String(passwordField.getPassword()), false);
        if (error != null) {
            javax.swing.JOptionPane.showMessageDialog(this, error, "Could not create account",
                    javax.swing.JOptionPane.WARNING_MESSAGE);
        } else {
            javax.swing.JOptionPane.showMessageDialog(this, "Account created. You can now sign in.",
                    "Account created", javax.swing.JOptionPane.INFORMATION_MESSAGE);
        }
    }

    private void showMenu(Component anchor) {
        JPopupMenu menu = new JPopupMenu();
        JMenuItem home = new JMenuItem("Popular games");
        home.addActionListener(event -> searchField.setText(""));
        menu.add(home);
        JMenu browse = new JMenu("Browse genres");
        menu.add(browse);
        for (String genre : catalog.genres()) {
            JMenuItem genreItem = new JMenuItem(genre);
            genreItem.addActionListener(event -> searchField.setText(genre));
            browse.add(genreItem);
        }
        menu.show(anchor, 0, anchor.getHeight());
    }

    private void renderContent() {
        displayedGame = null;
        content.removeAll();
        String query = searchField.getText().trim();
        if (query.isEmpty()) {
            renderHome();
        } else {
            renderSearchResults(query);
        }
        content.revalidate();
        content.repaint();
    }

    private void renderHome() {
        addSectionTitle("Popular");
        JPanel cards = new JPanel();
        cards.setBackground(Color.WHITE);
        cards.setLayout(new BoxLayout(cards, BoxLayout.X_AXIS));
        for (Game game : searchService.recommendations(catalog.all(), 6)) {
            cards.add(createGameCard(game));
            cards.add(Box.createHorizontalStrut(14));
        }
        JScrollPane cardScroller = new JScrollPane(cards);
        cardScroller.setPreferredSize(new Dimension(380, 250));
        cardScroller.setMaximumSize(new Dimension(Integer.MAX_VALUE, 250));
        cardScroller.setAlignmentX(Component.LEFT_ALIGNMENT);
        cardScroller.setBorder(null);
        cardScroller.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_AS_NEEDED);
        cardScroller.setVerticalScrollBarPolicy(ScrollPaneConstants.VERTICAL_SCROLLBAR_NEVER);
        cardScroller.getViewport().setBackground(Color.WHITE);
        content.add(cardScroller);
        content.add(Box.createVerticalStrut(34));

        addSectionTitle("Genre");
        List<String> genres = catalog.genres();
        JPanel genreGrid = new JPanel(new GridLayout(0, 2, 20, 24));
        genreGrid.setBackground(Color.WHITE);
        genreGrid.setBorder(BorderFactory.createEmptyBorder(6, 8, 4, 8));
        genreGrid.setAlignmentX(Component.LEFT_ALIGNMENT);
        for (String genre : genres) {
            JButton button = new JButton(genre);
            button.setFont(new Font(Font.SERIF, Font.PLAIN, 26));
            button.setBackground(MAUVE);
            button.setForeground(Color.BLACK);
            button.setFocusPainted(false);
            button.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(Color.BLACK, 1, true),
                    BorderFactory.createEmptyBorder(14, 8, 14, 8)));
            button.addActionListener(event -> searchField.setText(genre));
            genreGrid.add(button);
        }
        content.add(genreGrid);
    }

    private JPanel createGameCard(Game game) {
        JPanel card = new GameCard(game);
        card.setLayout(new BorderLayout());
        card.setPreferredSize(new Dimension(168, 240));
        card.setMinimumSize(new Dimension(168, 240));
        card.setMaximumSize(new Dimension(168, 240));
        card.setBorder(BorderFactory.createEmptyBorder(0, 0, 14, 0));
        JLabel genre = new JLabel(game.getGenre());
        genre.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 12));
        genre.setForeground(Color.WHITE);
        genre.setBorder(BorderFactory.createEmptyBorder(12, 12, 4, 12));
        card.add(genre, BorderLayout.NORTH);
        JPanel caption = new JPanel();
        caption.setOpaque(false);
        caption.setLayout(new BoxLayout(caption, BoxLayout.Y_AXIS));
        JLabel title = new JLabel("<html><div style='width:135px'>" + escapeHtml(game.getTitle()) + "</div></html>");
        title.setFont(new Font(Font.SERIF, Font.BOLD, 22));
        title.setForeground(Color.WHITE);
        JLabel subtitle = new JLabel(game.getReviewCount() + " reviews");
        subtitle.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 12));
        subtitle.setForeground(Color.WHITE);
        caption.add(title);
        caption.add(Box.createVerticalStrut(5));
        caption.add(subtitle);
        caption.setBorder(BorderFactory.createEmptyBorder(8, 12, 0, 8));
        card.add(caption, BorderLayout.SOUTH);
        makeClickable(card, () -> showGame(game));
        return card;
    }

    private void renderSearchResults(String query) {
        List<Game> results = searchService.search(catalog.all(), query);
        if (results.isEmpty()) {
            results = searchService.popularGames(catalog.all(), 6);
            addSectionTitle("Popular Games");
        } else {
            addSectionTitle("Search Results");
        }
        if (results.isEmpty()) {
            JLabel empty = new JLabel("No games available.");
            empty.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 15));
            empty.setForeground(new Color(95, 88, 98));
            empty.setBorder(BorderFactory.createEmptyBorder(16, 2, 0, 0));
            empty.setAlignmentX(Component.LEFT_ALIGNMENT);
            content.add(empty);
            return;
        }

        JPanel resultList = new JPanel();
        resultList.setOpaque(false);
        resultList.setLayout(new BoxLayout(resultList, BoxLayout.Y_AXIS));
        for (int i = 0; i < results.size(); i++) {
            Game game = results.get(i);
            JPanel row = new RoundedPanel(16, SEARCH_BACKGROUND);
            row.setLayout(new BorderLayout(4, 0));
            JLabel badge = new CircleBadge(game);
            badge.setPreferredSize(new Dimension(144, 144));
            badge.setMinimumSize(new Dimension(144, 144));
            badge.setMaximumSize(new Dimension(144, 144));
            JPanel text = new JPanel();
            text.setOpaque(false);
            text.setLayout(new BoxLayout(text, BoxLayout.Y_AXIS));
            JLabel title = new JLabel("<html><div style='width:205px'>"
                    + escapeHtml(game.getTitle()) + "</div></html>");
            title.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 15));
            JLabel description = new JLabel("<html><div style='width:205px'>"
                    + escapeHtml(game.getDescription()) + "</div></html>");
            description.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 13));
            description.setForeground(new Color(75, 70, 78));
            text.add(Box.createVerticalGlue());
            text.add(title);
            text.add(Box.createVerticalStrut(2));
            text.add(description);
            text.add(Box.createVerticalGlue());
            row.add(badge, BorderLayout.WEST);
            row.add(text, BorderLayout.CENTER);
            row.setBorder(BorderFactory.createEmptyBorder(8, 10, 8, 10));
            row.setAlignmentX(Component.LEFT_ALIGNMENT);
            makeClickable(row, () -> showGame(game));
            resultList.add(row);
            row.setMaximumSize(new Dimension(Integer.MAX_VALUE, row.getPreferredSize().height));
            if (i < results.size() - 1) {
                resultList.add(Box.createVerticalStrut(10));
            }
        }
        resultList.setAlignmentX(Component.LEFT_ALIGNMENT);
        content.add(resultList);
    }

    private void addSectionTitle(String text) {
        JLabel heading = new JLabel(text);
        heading.setFont(SERIF.deriveFont(46f));
        heading.setForeground(Color.BLACK);
        heading.setAlignmentX(Component.LEFT_ALIGNMENT);
        heading.setHorizontalAlignment(SwingConstants.LEFT);
        heading.setBorder(BorderFactory.createEmptyBorder(0, 0, 12, 0));
        heading.setMaximumSize(new Dimension(Integer.MAX_VALUE, heading.getPreferredSize().height));
        content.add(heading);
    }

    private void showGame(Game game) {
        searchField.setText("");
        renderGamePage(game);
    }

    private void renderGamePage(Game game) {
        displayedGame = game;
        content.removeAll();

        JButton backButton = new JButton("\u2190  Back to landing page");
        backButton.setAlignmentX(Component.LEFT_ALIGNMENT);
        backButton.setForeground(CORAL);
        backButton.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 14));
        backButton.setBorderPainted(false);
        backButton.setContentAreaFilled(false);
        backButton.setFocusPainted(false);
        backButton.addActionListener(event -> {
            searchField.setText("");
            renderContent();
        });
        content.add(backButton);
        content.add(Box.createVerticalStrut(12));

        int summaryWidth = Math.max(280, getWidth() - 74);
        int coverWidth = Math.min(150, Math.max(110, (int) (summaryWidth * 0.4)));
        int coverHeight = coverWidth * 3 / 2;
        int infoWidth = summaryWidth - coverWidth - 12;

        JPanel gameSummary = new JPanel(new BorderLayout(12, 0));
        gameSummary.setBackground(Color.WHITE);
        gameSummary.setPreferredSize(new Dimension(summaryWidth, coverHeight));
        gameSummary.setMaximumSize(new Dimension(Integer.MAX_VALUE, coverHeight));
        gameSummary.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel cover = new GameCard(game);
        cover.setLayout(new BorderLayout());
        cover.setPreferredSize(new Dimension(coverWidth, coverHeight));
        cover.setMinimumSize(new Dimension(coverWidth, coverHeight));
        cover.setMaximumSize(new Dimension(coverWidth, coverHeight));
        JLabel coverPlaceholder = new JLabel("GAME COVER", SwingConstants.CENTER);
        coverPlaceholder.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 14));
        coverPlaceholder.setForeground(new Color(255, 255, 255, 210));
        cover.add(coverPlaceholder, BorderLayout.CENTER);
        gameSummary.add(cover, BorderLayout.WEST);

        JPanel gameInfo = new JPanel();
        gameInfo.setBackground(Color.WHITE);
        gameInfo.setLayout(new BoxLayout(gameInfo, BoxLayout.Y_AXIS));
        JLabel title = new JLabel("<html><div style='width:" + Math.max(90, infoWidth - 86) + "px'>"
                + escapeHtml(game.getTitle()) + "</div></html>");
        title.setFont(SERIF.deriveFont(34f));
        JButton saveButton = new JButton(isGameSaved(game) ? "Saved" : "Save");
        saveButton.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 12));
        saveButton.setForeground(isGameSaved(game) ? Color.WHITE : CORAL);
        saveButton.setBackground(isGameSaved(game) ? CORAL : Color.WHITE);
        saveButton.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(CORAL, 1, true),
                BorderFactory.createEmptyBorder(5, 9, 5, 9)));
        saveButton.setFocusPainted(false);
        saveButton.setToolTipText(isGameSaved(game) ? "Remove from Saved Games" : "Save this game");
        saveButton.getAccessibleContext().setAccessibleName(
                isGameSaved(game) ? "Remove " + game.getTitle() + " from Saved Games"
                        : "Save " + game.getTitle());
        saveButton.addActionListener(event -> {
            User user = accounts.getCurrentUser();
            if (user == null) {
                javax.swing.JOptionPane.showMessageDialog(this,
                        "Sign in from the profile menu to save games.",
                        "Sign in required", javax.swing.JOptionPane.INFORMATION_MESSAGE);
                return;
            }
            updateSavedGame(game, !isGameSaved(game));
            renderGamePage(game);
        });
        JPanel titleRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        titleRow.setOpaque(false);
        titleRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        titleRow.add(title);
        titleRow.add(saveButton);
        gameInfo.add(titleRow);

        String supportedPlatforms = game.getPlatforms().isEmpty()
                ? "Not specified" : game.getPlatforms();
        JLabel platforms = new JLabel("<html><div style='width:" + (infoWidth - 10) + "px'>"
                + "Platforms: " + escapeHtml(supportedPlatforms) + "</div></html>");
        platforms.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 12));
        platforms.setForeground(new Color(90, 82, 91));
        platforms.setAlignmentX(Component.LEFT_ALIGNMENT);
        gameInfo.add(platforms);

        JLabel metadata = new JLabel("<html><div style='width:" + (infoWidth - 10) + "px'>"
                + escapeHtml(game.getGenre()) + " \u2022 " + escapeHtml(game.getDeveloper())
                + "<br>Released " + (game.getReleaseDate() == null
                        ? "TBA" : game.getReleaseDate()) + "</div></html>");
        metadata.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 12));
        metadata.setForeground(new Color(90, 82, 91));
        metadata.setAlignmentX(Component.LEFT_ALIGNMENT);
        gameInfo.add(metadata);
        gameInfo.add(Box.createVerticalStrut(8));

        RoundedPanel descriptionPanel = new RoundedPanel(4, new Color(249, 183, 184));
        descriptionPanel.setLayout(new BorderLayout());
        descriptionPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        JTextArea description = new JTextArea(game.getDescription());
        description.setEditable(false);
        description.setFocusable(false);
        description.setLineWrap(true);
        description.setWrapStyleWord(true);
        description.setOpaque(false);
        description.setFont(new Font(Font.SERIF, Font.PLAIN, 13));
        JScrollPane descriptionScroll = new JScrollPane(description);
        descriptionScroll.setBorder(null);
        descriptionScroll.setOpaque(false);
        descriptionScroll.getViewport().setOpaque(false);
        descriptionScroll.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        descriptionScroll.setVerticalScrollBarPolicy(ScrollPaneConstants.VERTICAL_SCROLLBAR_AS_NEEDED);
        descriptionScroll.setPreferredSize(new Dimension(Math.max(100, infoWidth - 32),
                Math.max(56, Math.min(90, coverHeight / 2))));
        JScrollBar descriptionBar = descriptionScroll.getVerticalScrollBar();
        descriptionBar.setUI(new RoundedScrollBarUI());
        descriptionBar.setOpaque(false);
        descriptionBar.setPreferredSize(new Dimension(SCROLLBAR_WIDTH, 0));
        descriptionPanel.add(descriptionScroll, BorderLayout.CENTER);
        descriptionPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        gameInfo.add(descriptionPanel);
        gameSummary.add(gameInfo, BorderLayout.CENTER);
        int summaryHeight = Math.max(coverHeight, gameInfo.getPreferredSize().height);
        gameSummary.setPreferredSize(new Dimension(summaryWidth, summaryHeight));
        gameSummary.setMaximumSize(new Dimension(Integer.MAX_VALUE, summaryHeight));
        content.add(gameSummary);
        content.add(Box.createVerticalStrut(16));

        addSectionTitle("User Reviews");
        JLabel rating = new JLabel(game.getReviewCount() == 0
                ? "No rating yet"
                : String.format("%.1f / 5  \u2022  %d reviews",
                        game.getOverallRating(), game.getReviewCount()));
        rating.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 14));
        rating.setForeground(new Color(90, 82, 91));
        rating.setAlignmentX(Component.LEFT_ALIGNMENT);
        content.add(rating);
        content.add(Box.createVerticalStrut(10));

        List<Review> reviews = game.getReviewsByVotes();
        if (reviews.isEmpty()) {
            JPanel emptyReviews = new RoundedPanel(16, SEARCH_BACKGROUND);
            emptyReviews.setLayout(new BorderLayout());
            emptyReviews.setBorder(BorderFactory.createEmptyBorder(18, 16, 18, 16));
            JLabel emptyMessage = new JLabel("<html><b>No reviews yet</b><br>"
                    + "Be the first to share what you think about " + escapeHtml(game.getTitle()) + ".</html>");
            emptyMessage.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 14));
            emptyReviews.add(emptyMessage, BorderLayout.CENTER);
            emptyReviews.setAlignmentX(Component.LEFT_ALIGNMENT);
            content.add(emptyReviews);
        } else {
            for (Review review : reviews) {
                content.add(createReviewCard(review));
                content.add(Box.createVerticalStrut(10));
            }
        }

        content.add(Box.createVerticalStrut(10));
        JButton leaveReview = new JButton("Leave a Review");
        leaveReview.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 15));
        leaveReview.setForeground(Color.WHITE);
        leaveReview.setBackground(CORAL);
        leaveReview.setFocusPainted(false);
        leaveReview.setBorder(BorderFactory.createEmptyBorder(12, 22, 12, 22));
        leaveReview.setAlignmentX(Component.LEFT_ALIGNMENT);
        leaveReview.addActionListener(event -> openReviewForm(game));
        content.add(leaveReview);

        content.revalidate();
        content.repaint();
        content.scrollRectToVisible(new java.awt.Rectangle(0, 0, 1, 1));
    }

    private boolean isGameSaved(Game game) {
        User user = accounts.getCurrentUser();
        if (user == null) {
            return false;
        }
        for (UserList list : user.getLists()) {
            if (list.getListName().equalsIgnoreCase("Saved Games")
                    && list.getGames().contains(game)) {
                return true;
            }
        }
        return false;
    }

    private boolean updateSavedGame(Game game, boolean shouldSave) {
        User user = accounts.getCurrentUser();
        if (user == null) {
            return false;
        }
        UserList savedGames = user.getOrCreateList("Saved Games");
        boolean changed = shouldSave ? savedGames.addGame(game) : savedGames.removeGame(game);
        if (!changed) {
            return true;
        }
        try {
            accounts.saveSavedGames(user);
            return true;
        } catch (java.io.IOException exception) {
            if (shouldSave) {
                savedGames.removeGame(game);
            } else {
                savedGames.addGame(game);
            }
            javax.swing.JOptionPane.showMessageDialog(this,
                    "Could not update saved games: " + exception.getMessage(),
                    "Save failed", javax.swing.JOptionPane.ERROR_MESSAGE);
            return false;
        }
    }

    private void renderSavedGames() {
        displayedGame = null;
        content.removeAll();
        JButton backButton = new JButton("\u2190  Back to landing page");
        backButton.setAlignmentX(Component.LEFT_ALIGNMENT);
        backButton.setForeground(CORAL);
        backButton.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 14));
        backButton.setBorderPainted(false);
        backButton.setContentAreaFilled(false);
        backButton.setFocusPainted(false);
        backButton.addActionListener(event -> renderContent());
        content.add(backButton);
        content.add(Box.createVerticalStrut(12));
        addSectionTitle("Saved Games");

        User user = accounts.getCurrentUser();
        List<Game> games = user.getOrCreateList("Saved Games").getGames();
        if (games.isEmpty()) {
            JLabel empty = new JLabel("Games you save will appear here.");
            empty.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 15));
            empty.setForeground(new Color(95, 88, 98));
            empty.setAlignmentX(Component.LEFT_ALIGNMENT);
            content.add(empty);
        } else {
            for (Game game : games) {
                JPanel row = new RoundedPanel(16, SEARCH_BACKGROUND);
                row.setLayout(new BorderLayout(8, 0));
                row.setBorder(BorderFactory.createEmptyBorder(10, 12, 10, 8));
                JLabel title = new JLabel(game.getTitle());
                title.setFont(new Font(Font.SERIF, Font.BOLD, 20));
                row.add(title, BorderLayout.CENTER);

                JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 4, 0));
                actions.setOpaque(false);
                JButton open = new JButton("Open");
                open.addActionListener(event -> showGame(game));
                JButton remove = new JButton("Remove");
                remove.addActionListener(event -> {
                    if (updateSavedGame(game, false)) {
                        renderSavedGames();
                    }
                });
                actions.add(open);
                actions.add(remove);
                row.add(actions, BorderLayout.EAST);
                row.setAlignmentX(Component.LEFT_ALIGNMENT);
                row.setMaximumSize(new Dimension(Integer.MAX_VALUE, row.getPreferredSize().height));
                content.add(row);
                content.add(Box.createVerticalStrut(10));
            }
        }
        content.revalidate();
        content.repaint();
    }

    private JPanel createReviewCard(Review review) {
        JPanel card = new RoundedPanel(16, SEARCH_BACKGROUND);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(BorderFactory.createEmptyBorder(14, 14, 14, 14));
        JLabel author = new JLabel(review.getAuthor().getUsername() + "  \u2022  "
                + review.getScore() + " / 5");
        author.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 15));
        author.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.add(author);

        JLabel disclosure = new JLabel(review.getDisclosure().getLabel());
        disclosure.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 12));
        disclosure.setForeground(new Color(95, 88, 98));
        disclosure.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.add(Box.createVerticalStrut(4));
        card.add(disclosure);

        JTextArea text = new JTextArea(review.getText());
        text.setEditable(false);
        text.setFocusable(false);
        text.setLineWrap(true);
        text.setWrapStyleWord(true);
        text.setColumns(28);
        text.setOpaque(false);
        text.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 14));
        text.setAlignmentX(Component.LEFT_ALIGNMENT);
        text.setMaximumSize(new Dimension(Integer.MAX_VALUE, Integer.MAX_VALUE));
        card.add(Box.createVerticalStrut(8));
        card.add(text);
        card.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, card.getPreferredSize().height));
        return card;
    }

    private void openReviewForm(Game game) {
        JTextField nameField = new JTextField();
        JComboBox<Integer> scoreField = new JComboBox<>(new Integer[] {5, 4, 3, 2, 1});
        JComboBox<Review.Disclosure> disclosureField =
                new JComboBox<>(Review.Disclosure.values());
        JTextArea reviewField = new JTextArea(5, 24);
        reviewField.setLineWrap(true);
        reviewField.setWrapStyleWord(true);

        JPanel form = new JPanel();
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        form.add(new JLabel("Your name"));
        form.add(nameField);
        form.add(Box.createVerticalStrut(8));
        form.add(new JLabel("Rating"));
        form.add(scoreField);
        form.add(Box.createVerticalStrut(8));
        form.add(new JLabel("How did you get this game?"));
        form.add(disclosureField);
        form.add(Box.createVerticalStrut(8));
        form.add(new JLabel("Your review"));
        form.add(new JScrollPane(reviewField));

        int result = javax.swing.JOptionPane.showConfirmDialog(this, form,
                "Review " + game.getTitle(), javax.swing.JOptionPane.OK_CANCEL_OPTION,
                javax.swing.JOptionPane.PLAIN_MESSAGE);
        if (result != javax.swing.JOptionPane.OK_OPTION) return;

        String username = nameField.getText().trim();
        String reviewText = reviewField.getText().trim();
        if (username.isEmpty() || reviewText.isEmpty()) {
            javax.swing.JOptionPane.showMessageDialog(this,
                    "Please enter your name and review.", "Missing information",
                    javax.swing.JOptionPane.WARNING_MESSAGE);
            return;
        }

        User reviewer = new User(nextGuestId++, username, "", "", false);
        Review review = new Review(nextReviewId++, reviewer, game, reviewText,
                (Integer) scoreField.getSelectedItem(),
                (Review.Disclosure) disclosureField.getSelectedItem());
        review.publishReview();
        renderGamePage(game);
    }

    private void makeClickable(Component component, Runnable action) {
        component.setCursor(java.awt.Cursor.getPredefinedCursor(java.awt.Cursor.HAND_CURSOR));
        component.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override public void mouseClicked(java.awt.event.MouseEvent event) { action.run(); }
        });
        if (component instanceof java.awt.Container) {
            for (Component child : ((java.awt.Container) component).getComponents()) {
                makeClickable(child, action);
            }
        }
    }

    private static Color cardColor(Game game) {
        Color[] colors = {
            new Color(30, 92, 102), new Color(48, 42, 99), new Color(40, 106, 90),
            new Color(132, 66, 66), new Color(57, 78, 123), new Color(105, 71, 116)
        };
        return colors[Math.floorMod(game.getTitle().hashCode(), colors.length)];
    }

    private static void paintCoverImage(Graphics2D graphics, BufferedImage image,
            int width, int height) {
        if (width <= 0 || height <= 0) {
            return;
        }
        double scale = Math.max((double) width / image.getWidth(),
                (double) height / image.getHeight());
        int imageWidth = (int) Math.ceil(image.getWidth() * scale);
        int imageHeight = (int) Math.ceil(image.getHeight() * scale);
        Graphics2D scaledGraphics = (Graphics2D) graphics.create();
        scaledGraphics.setRenderingHint(RenderingHints.KEY_INTERPOLATION,
                RenderingHints.VALUE_INTERPOLATION_BICUBIC);
        scaledGraphics.drawImage(image, (width - imageWidth) / 2,
                (height - imageHeight) / 2, imageWidth, imageHeight, null);
        scaledGraphics.dispose();
    }

    private static String escapeHtml(String text) {
        return text.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }

    private static final class PlaceholderTextField extends JTextField {
        private final String placeholder;

        private PlaceholderTextField(String placeholder) {
            this.placeholder = placeholder;
        }

        @Override protected void paintComponent(Graphics graphics) {
            super.paintComponent(graphics);
            if (getText().isEmpty() && !hasFocus()) {
                Graphics2D g = (Graphics2D) graphics.create();
                g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,
                        RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
                g.setColor(CORAL);
                g.setFont(getFont());
                g.drawString(placeholder, getInsets().left, getHeight() / 2 + g.getFontMetrics().getAscent() / 2 - 2);
                g.dispose();
            }
        }
    }

    private static class RoundedPanel extends JPanel {
        private final int radius;
        private final Color fill;

        private RoundedPanel(int radius, Color fill) {
            this.radius = radius;
            this.fill = fill;
            setOpaque(false);
        }

        @Override protected void paintComponent(Graphics graphics) {
            Graphics2D g = (Graphics2D) graphics.create();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g.setColor(fill);
            g.fillRoundRect(0, 0, getWidth(), getHeight(), radius, radius);
            g.dispose();
            super.paintComponent(graphics);
        }
    }

    private static final class RoundedScrollBarUI extends BasicScrollBarUI {
        @Override
        protected JButton createDecreaseButton(int orientation) {
            return createInvisibleButton();
        }

        @Override
        protected JButton createIncreaseButton(int orientation) {
            return createInvisibleButton();
        }

        @Override
        protected void paintTrack(Graphics graphics, javax.swing.JComponent component,
                Rectangle trackBounds) {
        }

        @Override
        protected void paintThumb(Graphics graphics, javax.swing.JComponent component,
                Rectangle thumbBounds) {
            if (thumbBounds.isEmpty()) return;
            Graphics2D g = (Graphics2D) graphics.create();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g.setColor(CORAL);
            int inset = 3;
            int width = Math.max(1, thumbBounds.width - inset * 2);
            int height = Math.max(1, thumbBounds.height - inset * 2);
            g.fillRoundRect(thumbBounds.x + inset, thumbBounds.y + inset,
                    width, height, Math.min(width, height), Math.min(width, height));
            g.dispose();
        }

        private JButton createInvisibleButton() {
            JButton button = new JButton();
            button.setOpaque(false);
            button.setContentAreaFilled(false);
            button.setBorderPainted(false);
            button.setPreferredSize(new Dimension(0, 0));
            button.setMinimumSize(new Dimension(0, 0));
            button.setMaximumSize(new Dimension(0, 0));
            return button;
        }
    }

    private final class GameCard extends JPanel {
        private final Color base;
        private final Game game;

        private GameCard(Game game) {
            setOpaque(false);
            this.game = game;
            base = cardColor(game);
            searchService.requestCoverImage(game,
                    () -> javax.swing.SwingUtilities.invokeLater(this::repaint));
        }

        @Override protected void paintComponent(Graphics graphics) {
            Graphics2D g = (Graphics2D) graphics.create();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g.setPaint(new GradientPaint(0, 0, base.brighter(), 0, getHeight(), base.darker()));
            g.fillRoundRect(0, 0, getWidth(), getHeight(), 24, 24);
            Shape previousClip = g.getClip();
            g.clip(new RoundRectangle2D.Double(0, 0, getWidth(), getHeight(), 24, 24));
            BufferedImage image = searchService.getCoverImage(game);
            paintCoverImage(g, image, getWidth(), getHeight());
            g.setClip(previousClip);
            g.setColor(new Color(255, 255, 255, 38));
            g.setStroke(new BasicStroke(1.5f));
            g.drawOval(getWidth() / 3, 42, getWidth() / 2, getWidth() / 2);
            g.dispose();
            super.paintComponent(graphics);
        }
    }

    private static final class MenuIcon implements javax.swing.Icon {
        @Override public int getIconWidth() { return 20; }
        @Override public int getIconHeight() { return 20; }
        @Override public void paintIcon(Component component, Graphics graphics, int x, int y) {
            Graphics2D g = (Graphics2D) graphics.create();
            g.setColor(new Color(45, 42, 47));
            g.setStroke(new BasicStroke(2));
            for (int i = 0; i < 3; i++) g.drawLine(x + 2, y + 5 + i * 5, x + 18, y + 5 + i * 5);
            g.dispose();
        }
    }

    private static final class SearchIcon implements javax.swing.Icon {
        private final Color color;
        private SearchIcon(Color color) { this.color = color; }
        @Override public int getIconWidth() { return 20; }
        @Override public int getIconHeight() { return 20; }
        @Override public void paintIcon(Component component, Graphics graphics, int x, int y) {
            Graphics2D g = (Graphics2D) graphics.create();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g.setColor(color);
            g.setStroke(new BasicStroke(2));
            g.drawOval(x + 3, y + 3, 10, 10);
            g.drawLine(x + 12, y + 12, x + 18, y + 18);
            g.dispose();
        }
    }

    private static final class AvatarIcon implements javax.swing.Icon {
        @Override public int getIconWidth() { return 32; }
        @Override public int getIconHeight() { return 32; }
        @Override public void paintIcon(Component component, Graphics graphics, int x, int y) {
            Graphics2D g = (Graphics2D) graphics.create();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g.setColor(new Color(55, 142, 194));
            g.fillOval(x, y, 30, 30);
            g.setColor(new Color(95, 187, 91));
            g.fillArc(x + 2, y + 3, 26, 24, 35, 115);
            g.fillArc(x + 4, y + 12, 24, 15, 195, 115);
            g.setColor(Color.WHITE);
            g.setStroke(new BasicStroke(1.2f));
            g.drawOval(x + 1, y + 1, 28, 28);
            g.drawLine(x + 5, y + 15, x + 25, y + 15);
            g.drawArc(x + 9, y + 3, 12, 24, 90, 180);
            g.drawArc(x + 9, y + 3, 12, 24, 270, 180);
            g.dispose();
        }
    }

    private static final class LightningIcon implements javax.swing.Icon {
        private final Color color;
        private LightningIcon(Color color) { this.color = color; }
        @Override public int getIconWidth() { return 23; }
        @Override public int getIconHeight() { return 32; }
        @Override public void paintIcon(Component component, Graphics graphics, int x, int y) {
            Graphics2D g = (Graphics2D) graphics.create();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g.setColor(color);
            g.setStroke(new BasicStroke(1.4f));
            int[] xs = {x + 14, x + 5, x + 11, x + 7, x + 19, x + 12, x + 14};
            int[] ys = {y + 1, y + 16, y + 16, y + 30, y + 12, y + 12, y + 1};
            g.drawPolyline(xs, ys, xs.length);
            g.dispose();
        }
    }

    private final class CircleBadge extends JLabel {
        private final Color fill;
        private final Game game;

        private CircleBadge(Game game) {
            super(game.getTitle().substring(0, 1).toUpperCase(), SwingConstants.CENTER);
            this.game = game;
            this.fill = cardColor(game);
            setForeground(Color.WHITE);
            setFont(new Font(Font.SERIF, Font.BOLD, 48));
            setPreferredSize(new Dimension(48, 48));
            setMinimumSize(new Dimension(48, 48));
            setOpaque(false);
            getAccessibleContext().setAccessibleName(game.getTitle() + " cover art");
            searchService.requestCoverImage(game,
                    () -> javax.swing.SwingUtilities.invokeLater(this::repaint));
        }
        @Override protected void paintComponent(Graphics graphics) {
            Graphics2D g = (Graphics2D) graphics.create();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int diameter = Math.min(getWidth(), getHeight());
            int x = (getWidth() - diameter) / 2;
            int y = (getHeight() - diameter) / 2;
            BufferedImage image = searchService.getLoadedCoverImage(game);
            if (image == null) {
                g.setColor(fill);
                g.fillOval(x, y, diameter, diameter);
            } else {
                Shape previousClip = g.getClip();
                g.clip(new java.awt.geom.Ellipse2D.Double(x, y, diameter, diameter));
                paintCoverImage(g, image, getWidth(), getHeight());
                g.setClip(previousClip);
            }
            g.dispose();
            if (image == null) {
                super.paintComponent(graphics);
            }
        }
    }
}
