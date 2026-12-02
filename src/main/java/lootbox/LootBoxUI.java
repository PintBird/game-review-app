package lootbox;

import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FlowLayout;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.RenderingHints;
import java.awt.Rectangle;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;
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
import javax.swing.JPanel;
import javax.swing.JPopupMenu;
import javax.swing.JScrollPane;
import javax.swing.JPasswordField;
import javax.swing.JScrollBar;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.JToggleButton;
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
    private Screen screen = Screen.HOME;
    private Game currentGame;
    private boolean reviewLoginPending;
    private Review pendingVoteReview;
    private int pendingVoteValue;
    private String gameNotice;
    private String loginError;
    private String registrationMessage;
    private String registrationError;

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
                screen = Screen.HOME;
                currentGame = null;
                pendingVoteReview = null;
                pendingVoteValue = 0;
                reviewLoginPending = false;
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
        avatar.addActionListener(event -> showAccountMenu(avatar));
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

    private void showAccountMenu(Component anchor) {
        JPopupMenu menu = new JPopupMenu();
        User user = accounts.getCurrentUser();
        if (user == null) {
            JMenuItem login = new JMenuItem("Log in");
            login.addActionListener(event -> {
                reviewLoginPending = false;
                pendingVoteReview = null;
                pendingVoteValue = 0;
                loginError = null;
                screen = Screen.LOGIN;
                renderContent();
            });
            menu.add(login);
            JMenuItem register = new JMenuItem("Create account");
            register.addActionListener(event -> {
                reviewLoginPending = false;
                pendingVoteReview = null;
                pendingVoteValue = 0;
                registrationError = null;
                registrationMessage = null;
                screen = Screen.REGISTER;
                renderContent();
            });
            menu.add(register);
        } else {
            JMenuItem username = new JMenuItem("Signed in as " + user.getUsername());
            username.setEnabled(false);
            menu.add(username);
            JMenuItem logout = new JMenuItem("Log out");
            logout.addActionListener(event -> {
                accounts.logout();
                loginError = null;
                reviewLoginPending = false;
                pendingVoteReview = null;
                pendingVoteValue = 0;
                screen = Screen.HOME;
                currentGame = null;
                renderContent();
            });
            menu.add(logout);
        }
        menu.show(anchor, 0, anchor.getHeight());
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
        content.removeAll();
        if (screen != Screen.HOME) {
            switch (screen) {
                case GAME:
                    if (currentGame == null) {
                        screen = Screen.HOME;
                        renderHome();
                    } else {
                        renderGamePage(currentGame);
                    }
                    break;
                case LOGIN:
                    renderLoginPage();
                    break;
                case REGISTER:
                    renderRegistrationPage();
                    break;
                case REVIEW:
                    renderReviewSubmissionPage();
                    break;
                default:
                    break;
            }
            content.revalidate();
            content.repaint();
            return;
        }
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
        addSectionTitle("Search Results");
        List<Game> results = searchService.search(catalog.all(), query);
        if (results.isEmpty()) {
            JLabel empty = new JLabel("No games found for \"" + query + "\".");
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
            JLabel badge = new CircleBadge(game.getTitle().substring(0, 1).toUpperCase(), cardColor(game));
            badge.setPreferredSize(new Dimension(144, 144));
            badge.setMinimumSize(new Dimension(144, 144));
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
        currentGame = game;
        gameNotice = null;
        screen = Screen.GAME;
        renderContent();
    }

    private void renderGamePage(Game game) {
        content.removeAll();

        JButton backButton = new JButton("\u2190  Back to landing page");
        backButton.setAlignmentX(Component.LEFT_ALIGNMENT);
        backButton.setForeground(CORAL);
        backButton.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 14));
        backButton.setBorderPainted(false);
        backButton.setContentAreaFilled(false);
        backButton.setFocusPainted(false);
        backButton.addActionListener(event -> {
            screen = Screen.HOME;
            currentGame = null;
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
        JLabel title = new JLabel("<html><div style='width:" + (infoWidth - 10) + "px'>"
                + escapeHtml(game.getTitle()) + "</div></html>");
        title.setFont(SERIF.deriveFont(34f));
        title.setAlignmentX(Component.LEFT_ALIGNMENT);
        gameInfo.add(title);

        JLabel metadata = new JLabel("<html><div style='width:" + (infoWidth - 10) + "px'>"
                + escapeHtml(game.getGenre()) + " \u2022 " + escapeHtml(game.getDeveloper())
                + "<br>Released " + game.getReleaseDate() + "</div></html>");
        metadata.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 12));
        metadata.setForeground(new Color(90, 82, 91));
        metadata.setAlignmentX(Component.LEFT_ALIGNMENT);
        gameInfo.add(metadata);
        gameInfo.add(Box.createVerticalStrut(8));

        RoundedPanel descriptionPanel = new RoundedPanel(4, new Color(249, 183, 184));
        descriptionPanel.setLayout(new BorderLayout());
        descriptionPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        JLabel description = new JLabel("<html><div style='width:" + (infoWidth - 32) + "px'>"
                + escapeHtml(game.getDescription()) + "</div></html>");
        description.setFont(new Font(Font.SERIF, Font.PLAIN, 13));
        descriptionPanel.add(description, BorderLayout.CENTER);
        descriptionPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        gameInfo.add(descriptionPanel);
        gameSummary.add(gameInfo, BorderLayout.CENTER);
        content.add(gameSummary);
        content.add(Box.createVerticalStrut(16));

        addSectionTitle("User Reviews");
        if (gameNotice != null) {
            JLabel notice = new JLabel(gameNotice);
            notice.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 13));
            notice.setForeground(new Color(90, 82, 91));
            notice.setAlignmentX(Component.LEFT_ALIGNMENT);
            content.add(notice);
            content.add(Box.createVerticalStrut(6));
        }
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
        leaveReview.setText("Write a Review");
        leaveReview.addActionListener(event -> {
            currentGame = game;
            if (accounts.getCurrentUser() == null) {
                pendingVoteReview = null;
                pendingVoteValue = 0;
                reviewLoginPending = true;
                loginError = null;
                gameNotice = null;
                screen = Screen.LOGIN;
            } else {
                reviewLoginPending = false;
                gameNotice = null;
                screen = Screen.REVIEW;
            }
            renderContent();
        });
        content.add(leaveReview);

        content.revalidate();
        content.repaint();
        content.scrollRectToVisible(new java.awt.Rectangle(0, 0, 1, 1));
    }

    private JPanel createReviewCard(Review review) {
        JPanel card = new RoundedPanel(16, SEARCH_BACKGROUND);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(BorderFactory.createEmptyBorder(14, 14, 14, 14));
        JLabel author = new JLabel(review.getAuthor().getUsername() + "  \u2022  "
                + review.getScore() + " / 5");
        author.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 15));
        author.setAlignmentX(Component.LEFT_ALIGNMENT);
        JPanel header = new JPanel(new BorderLayout(8, 0));
        header.setOpaque(false);
        header.add(author, BorderLayout.WEST);

        User currentUser = accounts.getCurrentUser();
        int currentVote = review.getVoteValue(currentUser);
        JPanel voteControls = new JPanel(new FlowLayout(FlowLayout.LEFT, 1, 0));
        voteControls.setOpaque(false);
        JButton upvote = createVoteButton(true, currentVote == 1, "Upvote this review");
        JLabel voteCount = new JLabel(Integer.toString(review.getVoteCount()));
        voteCount.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 14));
        voteCount.setForeground(new Color(75, 70, 78));
        JButton downvote = createVoteButton(false, currentVote == -1, "Downvote this review");
        upvote.addActionListener(event -> voteOnReview(review, 1));
        downvote.addActionListener(event -> voteOnReview(review, -1));
        voteControls.add(upvote);
        voteControls.add(voteCount);
        voteControls.add(downvote);
        header.add(voteControls, BorderLayout.CENTER);
        header.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.add(header);

        JLabel disclosure = new JLabel(review.getDisclosure().getLabel());
        disclosure.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 12));
        disclosure.setForeground(new Color(95, 88, 98));
        disclosure.setAlignmentX(Component.LEFT_ALIGNMENT);

        int textWidth = Math.max(220, getWidth() - 150);
        int reviewRows = countWrappedLines(review.getText(),
                getFontMetrics(new Font(Font.SANS_SERIF, Font.PLAIN, 14)), textWidth);
        JTextArea text = new JTextArea(review.getText(), reviewRows, 28);
        text.setEditable(false);
        text.setFocusable(false);
        text.setLineWrap(true);
        text.setWrapStyleWord(true);
        text.setColumns(28);
        text.setOpaque(false);
        text.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 14));
        text.setMargin(new Insets(0, 0, 0, 0));
        text.setAlignmentX(Component.LEFT_ALIGNMENT);
        text.setMaximumSize(new Dimension(Integer.MAX_VALUE, Integer.MAX_VALUE));

        JPanel reviewBody = new JPanel();
        reviewBody.setOpaque(false);
        reviewBody.setLayout(new BoxLayout(reviewBody, BoxLayout.Y_AXIS));
        reviewBody.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0));
        reviewBody.setAlignmentX(Component.LEFT_ALIGNMENT);
        reviewBody.add(disclosure);
        reviewBody.add(Box.createVerticalStrut(8));
        reviewBody.add(text);
        card.add(Box.createVerticalStrut(4));
        card.add(reviewBody);
        card.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, card.getPreferredSize().height));
        return card;
    }

    private JButton createVoteButton(boolean up, boolean active, String accessibleName) {
        JButton button = new JButton(new VoteArrowIcon(up, active ? CORAL : new Color(125, 116, 128)));
        button.setToolTipText(accessibleName);
        button.getAccessibleContext().setAccessibleName(accessibleName);
        button.setBorder(BorderFactory.createEmptyBorder(3, 1, 3, 1));
        button.setContentAreaFilled(active);
        button.setBackground(new Color(255, 224, 225));
        button.setBorderPainted(false);
        button.setFocusPainted(false);
        return button;
    }

    private void voteOnReview(Review review, int value) {
        User voter = accounts.getCurrentUser();
        if (voter == null) {
            pendingVoteReview = review;
            pendingVoteValue = value;
            currentGame = review.getGame();
            reviewLoginPending = false;
            loginError = null;
            screen = Screen.LOGIN;
            renderContent();
            return;
        }
        applyVote(review, voter, value);
        currentGame = review.getGame();
        screen = Screen.GAME;
        renderContent();
    }

    private void applyVote(Review review, User voter, int value) {
        boolean accepted = value > 0 ? review.upvote(voter) : review.downvote(voter);
        gameNotice = accepted ? "Your vote has been recorded."
                : "You cannot vote on your own review.";
    }

    private void renderLoginPage() {
        addSectionTitle("Log In");
        JPanel form = createAuthPanel();
        String loginPrompt = pendingVoteReview != null
                ? "Log in to vote on " + pendingVoteReview.getAuthor().getUsername()
                        + "'s review of " + currentGame.getTitle() + "."
                : currentGame == null ? "Log in to your LootBox account."
                : "Log in to write a review for " + currentGame.getTitle() + ".";
        JLabel intro = new JLabel(loginPrompt);
        intro.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 14));
        intro.setForeground(new Color(90, 82, 91));
        form.add(intro);
        form.add(Box.createVerticalStrut(18));

        JTextField usernameField = new JTextField();
        JPasswordField passwordField = new JPasswordField();
        addFormField(form, "Username", usernameField);
        addFormField(form, "Password", passwordField);
        JLabel error = createFormMessage(loginError, new Color(154, 65, 65));
        form.add(error);

        JButton login = createPrimaryButton("Log In");
        login.addActionListener(event -> {
            User user = accounts.login(usernameField.getText().trim(),
                    new String(passwordField.getPassword()));
            if (user == null) {
                error.setText("Incorrect username or password.");
                return;
            }
            loginError = null;
            if (pendingVoteReview != null) {
                Review review = pendingVoteReview;
                int voteValue = pendingVoteValue;
                pendingVoteReview = null;
                pendingVoteValue = 0;
                reviewLoginPending = false;
                applyVote(review, user, voteValue);
                currentGame = review.getGame();
                screen = Screen.GAME;
            } else {
                screen = reviewLoginPending && currentGame != null
                        ? Screen.REVIEW : currentGame == null ? Screen.HOME : Screen.GAME;
                reviewLoginPending = false;
            }
            renderContent();
        });
        form.add(login);

        JButton register = createTextButton("Create an account");
        register.addActionListener(event -> {
            loginError = null;
            registrationError = null;
            registrationMessage = null;
            screen = Screen.REGISTER;
            renderContent();
        });
        form.add(Box.createVerticalStrut(10));
        form.add(register);

        JButton back = createTextButton(currentGame == null ? "Back to games" : "Back to game");
        back.addActionListener(event -> {
            loginError = null;
            reviewLoginPending = false;
            pendingVoteReview = null;
            pendingVoteValue = 0;
            screen = currentGame == null ? Screen.HOME : Screen.GAME;
            renderContent();
        });
        form.add(back);
        content.add(form);
    }

    private void renderRegistrationPage() {
        addSectionTitle("Create Account");
        JPanel form = createAuthPanel();
        JTextField usernameField = new JTextField();
        JTextField emailField = new JTextField();
        JPasswordField passwordField = new JPasswordField();
        addFormField(form, "Username", usernameField);
        addFormField(form, "Email", emailField);
        addFormField(form, "Password (at least 8 characters)", passwordField);
        JLabel message = createFormMessage(
                registrationError != null ? registrationError : registrationMessage,
                registrationError != null ? new Color(154, 65, 65) : new Color(55, 120, 80));
        form.add(message);

        JButton createAccount = createPrimaryButton("Create Account");
        createAccount.addActionListener(event -> {
            String error = accounts.register(usernameField.getText().trim(),
                    emailField.getText().trim(), new String(passwordField.getPassword()), false);
            if (error != null) {
                message.setForeground(new Color(154, 65, 65));
                message.setText(error);
                return;
            }
            registrationError = null;
            registrationMessage = null;
            loginError = "Account created. Log in to continue.";
            screen = Screen.LOGIN;
            renderContent();
        });
        form.add(createAccount);

        JButton back = createTextButton("Back to log in");
        back.addActionListener(event -> {
            registrationError = null;
            registrationMessage = null;
            screen = Screen.LOGIN;
            renderContent();
        });
        form.add(Box.createVerticalStrut(10));
        form.add(back);
        content.add(form);
    }

    private void renderReviewSubmissionPage() {
        User user = accounts.getCurrentUser();
        if (user == null) {
            screen = Screen.LOGIN;
            renderLoginPage();
            return;
        }
        if (currentGame == null) {
            screen = Screen.HOME;
            renderHome();
            return;
        }

        addSectionTitle("Write a Review");
        JPanel form = createAuthPanel();
        JLabel gameTitle = new JLabel("Reviewing " + currentGame.getTitle());
        gameTitle.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 16));
        form.add(gameTitle);
        form.add(Box.createVerticalStrut(18));

        JLabel ratingLabel = new JLabel("Your rating");
        ratingLabel.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 14));
        ratingLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        form.add(ratingLabel);
        JPanel stars = new JPanel(new FlowLayout(FlowLayout.LEFT, 2, 0));
        stars.setOpaque(false);
        stars.setAlignmentX(Component.LEFT_ALIGNMENT);
        int[] selectedRating = {5};
        JButton[] starButtons = new JButton[5];
        for (int i = 0; i < starButtons.length; i++) {
            final int score = i + 1;
            JButton star = new JButton("\u2605");
            star.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 30));
            star.setBorderPainted(false);
            star.setContentAreaFilled(false);
            star.setFocusPainted(false);
            star.setBorder(BorderFactory.createEmptyBorder(0, 3, 0, 3));
            star.addActionListener(event -> {
                selectedRating[0] = score;
                updateStars(starButtons, selectedRating[0]);
            });
            starButtons[i] = star;
            stars.add(star);
        }
        updateStars(starButtons, selectedRating[0]);
        stars.setMaximumSize(new Dimension(Integer.MAX_VALUE, stars.getPreferredSize().height));
        form.add(stars);
        form.add(Box.createVerticalStrut(12));

        JComboBox<Review.Disclosure> disclosureField =
                new JComboBox<>(Review.Disclosure.values());
        addFormField(form, "How did you get this game?", disclosureField);
        JTextArea reviewField = new JTextArea(7, 24);
        reviewField.setLineWrap(true);
        reviewField.setWrapStyleWord(true);
        reviewField.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 14));
        reviewField.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        JScrollPane reviewScroll = new JScrollPane(reviewField);
        reviewScroll.setPreferredSize(new Dimension(320, 150));
        addFormField(form, "Your review", reviewScroll);

        JLabel error = createFormMessage("", new Color(154, 65, 65));
        form.add(error);
        JButton submit = createPrimaryButton("Submit Review");
        submit.addActionListener(event -> {
            String text = reviewField.getText().trim();
            if (text.isEmpty()) {
                error.setText("Please write your review before submitting.");
                return;
            }
            Review review = new Review(nextReviewId++, user, currentGame, text,
                    selectedRating[0], (Review.Disclosure) disclosureField.getSelectedItem());
            review.publishReview();
            reviewLoginPending = false;
            gameNotice = null;
            screen = Screen.GAME;
            renderContent();
        });
        form.add(submit);

        JButton cancel = createTextButton("Cancel");
        cancel.addActionListener(event -> {
            screen = Screen.GAME;
            renderContent();
        });
        form.add(Box.createVerticalStrut(8));
        form.add(cancel);
        content.add(form);
    }

    private JPanel createAuthPanel() {
        JPanel panel = new RoundedPanel(16, SEARCH_BACKGROUND);
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(BorderFactory.createEmptyBorder(18, 18, 18, 18));
        panel.setAlignmentX(Component.LEFT_ALIGNMENT);
        panel.setMaximumSize(new Dimension(Integer.MAX_VALUE, Integer.MAX_VALUE));
        return panel;
    }

    private void addFormField(JPanel form, String label, Component field) {
        JLabel fieldLabel = new JLabel(label);
        fieldLabel.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 13));
        fieldLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        form.add(fieldLabel);
        form.add(Box.createVerticalStrut(5));
        if (field instanceof javax.swing.JComponent) {
            ((javax.swing.JComponent) field).setAlignmentX(Component.LEFT_ALIGNMENT);
        }
        if (field instanceof JTextField || field instanceof JComboBox) {
            field.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
            if (field instanceof JTextField) {
                ((JTextField) field).setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(new Color(210, 199, 210)),
                        BorderFactory.createEmptyBorder(7, 9, 7, 9)));
            }
        }
        form.add(field);
        form.add(Box.createVerticalStrut(14));
    }

    private JLabel createFormMessage(String text, Color color) {
        JLabel message = new JLabel(text == null ? "" : text);
        message.setForeground(color);
        message.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 13));
        message.setAlignmentX(Component.LEFT_ALIGNMENT);
        message.setBorder(BorderFactory.createEmptyBorder(3, 0, 10, 0));
        return message;
    }

    private JButton createPrimaryButton(String text) {
        JButton button = new JButton(text);
        button.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 15));
        button.setForeground(Color.WHITE);
        button.setBackground(CORAL);
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createEmptyBorder(11, 20, 11, 20));
        button.setAlignmentX(Component.LEFT_ALIGNMENT);
        return button;
    }

    private JButton createTextButton(String text) {
        JButton button = new JButton(text);
        button.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 14));
        button.setForeground(CORAL);
        button.setBorderPainted(false);
        button.setContentAreaFilled(false);
        button.setFocusPainted(false);
        button.setAlignmentX(Component.LEFT_ALIGNMENT);
        return button;
    }

    private static void updateStars(JButton[] stars, int rating) {
        for (int i = 0; i < stars.length; i++) {
            stars[i].setForeground(i < rating ? new Color(238, 166, 42) : new Color(155, 145, 155));
            stars[i].setToolTipText((i + 1) + " star" + (i == 0 ? "" : "s"));
        }
    }

    private static int countWrappedLines(String text, java.awt.FontMetrics metrics, int width) {
        int lines = 0;
        for (String paragraph : text.split("\\R", -1)) {
            if (paragraph.isEmpty()) {
                lines++;
                continue;
            }
            int lineWidth = 0;
            for (String word : paragraph.split("\\s+")) {
                int wordWidth = metrics.stringWidth(word);
                if (lineWidth > 0 && lineWidth + metrics.charWidth(' ') + wordWidth > width) {
                    lines++;
                    lineWidth = 0;
                }
                if (wordWidth > width) {
                    if (lineWidth > 0) {
                        lines++;
                        lineWidth = 0;
                    }
                    int wrappedWordLines = (wordWidth + width - 1) / width;
                    lines += wrappedWordLines - 1;
                    lineWidth = wordWidth % width;
                } else {
                    lineWidth += (lineWidth == 0 ? 0 : metrics.charWidth(' ')) + wordWidth;
                }
            }
            if (lineWidth > 0) {
                lines++;
            }
        }
        return Math.max(1, lines);
    }

    private enum Screen {
        HOME,
        GAME,
        LOGIN,
        REGISTER,
        REVIEW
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

    private static final class GameCard extends JPanel {
        private final Color base;

        private GameCard(Game game) {
            setOpaque(false);
            base = cardColor(game);
        }

        @Override protected void paintComponent(Graphics graphics) {
            Graphics2D g = (Graphics2D) graphics.create();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g.setPaint(new GradientPaint(0, 0, base.brighter(), 0, getHeight(), base.darker()));
            g.fillRoundRect(0, 0, getWidth(), getHeight(), 24, 24);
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

    private static final class VoteArrowIcon implements javax.swing.Icon {
        private final boolean up;
        private final Color color;

        private VoteArrowIcon(boolean up, Color color) {
            this.up = up;
            this.color = color;
        }

        @Override public int getIconWidth() { return 18; }
        @Override public int getIconHeight() { return 16; }

        @Override
        public void paintIcon(Component component, Graphics graphics, int x, int y) {
            Graphics2D g = (Graphics2D) graphics.create();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g.setColor(color);
            if (up) {
                g.fillPolygon(new int[] {x + 1, x + 9, x + 17},
                        new int[] {y + 7, y, y + 7}, 3);
                g.fillRoundRect(x + 6, y + 6, 6, 10, 3, 3);
            } else {
                g.fillRoundRect(x + 6, y, 6, 10, 3, 3);
                g.fillPolygon(new int[] {x + 1, x + 9, x + 17},
                        new int[] {y + 8, y + 15, y + 8}, 3);
            }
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

    private static final class CircleBadge extends JLabel {
        private final Color fill;
        private CircleBadge(String text, Color fill) {
            super(text, SwingConstants.CENTER);
            this.fill = fill;
            setForeground(Color.WHITE);
            setFont(new Font(Font.SERIF, Font.BOLD, 48));
            setPreferredSize(new Dimension(48, 48));
            setMinimumSize(new Dimension(48, 48));
            setOpaque(false);
        }
        @Override protected void paintComponent(Graphics graphics) {
            Graphics2D g = (Graphics2D) graphics.create();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g.setColor(fill);
            int diameter = Math.min(getWidth(), getHeight());
            int x = (getWidth() - diameter) / 2;
            int y = (getHeight() - diameter) / 2;
            g.fillOval(x, y, diameter, diameter);
            g.dispose();
            super.paintComponent(graphics);
        }
    }
}
