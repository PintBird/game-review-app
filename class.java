import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Main {
    public static void main(String[] args) {
        // Setup sample games in :GameCatalog
        List<Game> catalogGames = List.of(
            new Game("Stardew Valley", "Relaxing farming and life sim.", 14.99),
            new Game("Tetris Effect", "Puzzle game with music and visuals.", 29.99)
        );
        GameCatalog gameCatalog = new GameCatalog(catalogGames);

        // 1. Casual Gamer calls searchGame(query)
        String casualGamerQuery = "Tetris";
        List<Game> results = gameCatalog.searchGame(casualGamerQuery);

        // [3a. Games found] vs [3b. No games found]
        if (!results.isEmpty()) {
            System.out.println("Casual Gamer received " + results.size() + " game(s):");
            for (Game g : results) {
                System.out.println(" - " + g.getTitle());
            }
        } else {
            System.out.println("Casual Gamer received an empty list.");
        }
    }
}

class Game {
    private final String title;
    private final String description;
    private final double price;

    public Game(String title, String description, double price) {
        this.title = title;
        this.description = description;
        this.price = price;
    }

    public String getTitle() {
        return title;
    }

    // 2 & 3. Called by :GameCatalog to get/return game details
    public String displayDetails() {
        return "Title: " + title + " | Description: " + description + " | Price: $" + price;
    }
}

class GameCatalog {
    private final List<Game> games;

    public GameCatalog(List<Game> games) {
        this.games = games;
    }

    // 1. searchGame(query)
    public List<Game> searchGame(String query) {
        List<Game> results = new ArrayList<>();

        for (Game game : games) {
            if (game.getTitle().toLowerCase().contains(query.toLowerCase())) {
                // 2. displayDetails() on game:Game
                String details = game.displayDetails();

                // 3. Return game details (used here for logging/verification)
                System.out.println("[GameCatalog] Retrieved details -> " + details);

                results.add(game);
            }
        }

        // [3a. Games found] -> 4. Return List<Game> results
        // [3b. No games found] -> 5. Return empty List<Game>
        if (results.isEmpty()) {
            return Collections.emptyList();
        }
        return results;
    }
}
