package lootbox;

import java.time.LocalDate;
import java.util.*;

public class Main {
    private static final Scanner in = new Scanner(System.in);
    private static final GameCatalog catalog = new GameCatalog();
    private static final AdminGame adminGame = new AdminGame(catalog);
    private static final AuthService accounts = new AuthService();
    private static User me;
    private static int reviewIds = 1;
    private static final GameSearchService searchService = new GameSearchService();

    public static void main(String[] args) {
        DemoData.seed(catalog, accounts);
        seed();
        while (true) {
            System.out.println("\n=== LootBox ===" + (me != null ? "  (" + me.getUsername() + ")" : ""));
            System.out.println("1) Search  2) Browse by genre  "
                    + (me == null ? "3) Register  4) Log in" : "3) My lists  4) Log out")
                    + (isAdmin() ? "  5) Add game  6) Edit game" : "") + "  0) Exit");
            switch (ask("> ")) {
                case "1": search(); break;
                case "2": browse(); break;
                case "3": if (me == null) register(); else myLists(); break;
                case "4": if (me == null) login(); else { me.logout(); accounts.logout(); me = null; } break;
                case "5": if (isAdmin()) addGame(); break;
                case "6": if (isAdmin()) editGame(); break;
                case "0": return;
                default: System.out.println("Unknown option.");
            }
        }
    }

    
    private static String ask(String p) {
        System.out.print(p);
        if (!in.hasNextLine()) System.exit(0);
        return in.nextLine().trim();
    }

    private static int askInt(String p, int min, int max) {
        try {
            int n = Integer.parseInt(ask(p));
            if (n >= min && n <= max) return n;
        } catch (NumberFormatException ignored) { }
        System.out.println("Invalid choice.");
        return -1;
    }

    private static boolean isAdmin() { return me != null && me.isAdmin(); }

    private static boolean requireLogin() {
        if (me == null) System.out.println("Please log in first.");
        return me != null;
    }

    
    private static void register() {
        String name = ask("Username: "), email = ask("Email: "), pw = ask("Password (8+ chars): ");
        String error = accounts.register(name, email, pw, false);
        System.out.println(error == null ? "Account created. You can log in now." : error);
    }

    private static void login() {
        User u = accounts.login(ask("Username: "), ask("Password: "));
        if (u == null) System.out.println("Wrong username or password.");
        else { me = u; System.out.println("Welcome, " + u.getUsername() + "!"); }
    }

    
    private static void search() {
        List<Game> results = searchService.search(catalog.all(), ask("Search title: "));
        if (results.isEmpty()) {
            // Show trending + new as fallback
            results = searchService.recommendations(catalog.all(), 3);
        }
        pickGame(results);
    }

    private static void browse() {
        List<String> genres = catalog.genres();
        for (int i = 0; i < genres.size(); i++) System.out.println((i + 1) + ") " + genres.get(i));
        int n = askInt("Genre #: ", 1, genres.size());
        if (n > 0) pickGame(catalog.byGenre(genres.get(n - 1)));
    }

    private static void pickGame(List<Game> list) {
        for (int i = 0; i < list.size(); i++)
            System.out.println((i + 1) + ") " + list.get(i).getTitle() + " - " + list.get(i).getDescription());
        int n = askInt("Open game # (0 = back): ", 0, list.size());
        if (n > 0) showGame(list.get(n - 1));
    }

    // ---------- game page ----------
    private static void showGame(Game g) {
        while (true) {
            System.out.println("\n" + g.displayDetails() + "\n--- Game Reviews ---");
            List<Review> rs = g.getReviewsByVotes();
            if (rs.isEmpty()) System.out.println("No reviews yet.");
            for (int i = 0; i < rs.size(); i++) System.out.println((i + 1) + ". " + rs.get(i));
            switch (ask("[w]rite review  [v]ote  [l]ist  [b]ack > ").toLowerCase()) {
                case "w": if (requireLogin()) writeReview(g); break;
                case "v": if (requireLogin() && !rs.isEmpty()) vote(rs); break;
                case "l": if (requireLogin()) addToList(g); break;
                case "b": return;
                default: System.out.println("Unknown option.");
            }
        }
    }

    private static void writeReview(Game g) {
        int score = askInt("Score 1-5: ", 1, 5);
        if (score < 0) return;
        Review.Disclosure[] d = Review.Disclosure.values();
        for (int i = 0; i < d.length; i++) System.out.println((i + 1) + ") " + d[i].getLabel());
        int dn = askInt("How did you get this game? ", 1, d.length);
        if (dn < 0) return;
        String text = ask("Review: ");
        new Review(reviewIds++, me, g, text, score, d[dn - 1]).publishReview();
        System.out.println("Review published.");
    }

    private static void vote(List<Review> rs) {
        int n = askInt("Review #: ", 1, rs.size());
        if (n < 0) return;
        String dir = ask("[u]p or [d]own: ").toLowerCase();
        Review r = rs.get(n - 1);
        boolean ok = dir.startsWith("u") ? r.upvote(me) : dir.startsWith("d") && r.downvote(me);
        System.out.println(ok ? "Vote recorded." : "You can't vote on your own review (or invalid choice).");
    }

    
    private static void addToList(Game g) {
        if (me.getLists().isEmpty()) me.createList("Favorites");
        List<UserList> ls = me.getLists();
        for (int i = 0; i < ls.size(); i++) System.out.println((i + 1) + ") " + ls.get(i).getListName());
        int n = askInt("Add to list #: ", 1, ls.size());
        if (n < 0) return;
        System.out.println(ls.get(n - 1).addGame(g) ? "Added to " + ls.get(n - 1).getListName() + "."
                : "That game is already in your list.");
    }

    private static void myLists() {
        while (true) {
            for (UserList l : me.getLists()) {
                System.out.println("\n" + l.getListName() + " (" + l.getGameCount() + ")");
                for (Game g : l.getGames()) System.out.println("  - " + g.getTitle());
            }
            String c = ask("\n[c]reate list  [b]ack > ").toLowerCase();
            if (c.equals("c")) me.createList(ask("List name: "));
            else if (c.equals("b")) return;
        }
    }

    
    private static LocalDate askDate(String p, LocalDate fallback) {
        String s = ask(p);
        if (s.isEmpty()) return fallback;
        try { return LocalDate.parse(s); } catch (Exception e) { System.out.println("Invalid date (use YYYY-MM-DD)."); return fallback; }
    }

    private static void addGame() {
        String title = ask("Title: "), description = ask("Description: ");
        String genre = ask("Genre: "), developer = ask("Developer: ");
        LocalDate date = askDate("Release date (YYYY-MM-DD): ", null);
        String error = adminGame.addGame(me, title, description, genre, developer, date);
        System.out.println(error == null ? "Game added." : error);
    }

    private static void editGame() {
        List<Game> all = catalog.all();
        for (int i = 0; i < all.size(); i++) System.out.println((i + 1) + ") " + all.get(i).getTitle());
        int n = askInt("Game #: ", 1, all.size());
        if (n < 0) return;
        Game g = all.get(n - 1);
        System.out.println("Press Enter to keep the current value.");
        String title = ask("Title [" + g.getTitle() + "]: ");
        String genre = ask("Genre [" + g.getGenre() + "]: ");
        String developer = ask("Developer [" + g.getDeveloper() + "]: ");
        LocalDate date = askDate("Release date [" + g.getReleaseDate() + "]: ", null);
        String error = adminGame.editGame(me, g.getGameId(), title, genre, developer, date);
        System.out.println(error == null ? "Game updated." : error);
    }

    
    private static void seed() {
        accounts.register("admin", "admin@lootbox.dev", "admin123", true);
        Game h2 = catalog.addGame("Hades 2", "Battle beyond the Underworld using dark sorcery to take on the Titan of Time in this bewitching sequel to the award-winning rogue-like dungeon crawler.", "Action", "Supergiant Games", LocalDate.of(2025, 9, 25));
        catalog.addGame("Hades", "Defy the god of the dead", "Action", "Supergiant Games", LocalDate.of(2020, 9, 17));
        catalog.addGame("Pyre", "Pyre is a party-based RPG", "Adventure", "Supergiant Games", LocalDate.of(2017, 7, 25));
        catalog.addGame("Marvel Rivals", "Team-based hero shooter", "Action", "NetEase Games", LocalDate.of(2024, 12, 6));
        catalog.addGame("Cuphead", "Run-and-gun boss rush in 1930s cartoon style", "Platformer", "Studio MDHR", LocalDate.of(2017, 9, 29));
        catalog.addGame("Subnautica", "Survive on an alien ocean world", "Survival", "Unknown Worlds", LocalDate.of(2018, 1, 23));
        accounts.register("PintBird", "pintbird@example.com", "password1", false);
        User pb = accounts.getUser("PintBird");
        new Review(reviewIds++, pb, h2, "Hades II is more Hades, and that's not a bad thing. But after a fantastic first stretch, the endgame drags, progression stops changing how you play, and the story doesn't land the way the first game's did. It feels more like a big expansion than a true sequel.", 4, Review.Disclosure.PURCHASED).publishReview();
    }
}