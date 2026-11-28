package lootbox;

import java.time.LocalDate;

// Lets an administrator add games and edit their title, genre, developer and release date.
// Both methods return null if it worked, or an error message if it didn't.
public class AdminGame {

    private GameCatalog catalog;

    public AdminGame(GameCatalog catalog) {
        this.catalog = catalog;
    }

    public String addGame(User user, String title, String description, String genre,
                          String developer, LocalDate releaseDate) {
        if (!isAdmin(user)) {
            return "Only an administrator can add games.";
        }
        title = clean(title);
        genre = clean(genre);
        developer = clean(developer);

        if (title.isEmpty()) {
            return "Title is required.";
        }
        if (genre.isEmpty()) {
            return "Genre is required.";
        }
        if (developer.isEmpty()) {
            return "Developer is required.";
        }
        if (releaseDate == null) {
            return "Release date is required.";
        }
        if (titleTaken(title, null)) {
            return "A game with that title already exists.";
        }

        catalog.addGame(title, clean(description), genre, developer, releaseDate);
        return null;
    }

    // A blank (or null) value means "keep the old value".
    public String editGame(User user, int gameId, String title, String genre,
                           String developer, LocalDate releaseDate) {
        if (!isAdmin(user)) {
            return "Only an administrator can edit games.";
        }
        Game game = findGame(gameId);
        if (game == null) {
            return "Game not found.";
        }
        title = clean(title);
        genre = clean(genre);
        developer = clean(developer);

        if (!title.isEmpty() && titleTaken(title, game)) {
            return "A game with that title already exists.";
        }

        // All checks passed, so make the changes.
        if (!title.isEmpty()) {
            game.setTitle(title);
        }
        if (!genre.isEmpty()) {
            game.setGenre(genre);
        }
        if (!developer.isEmpty()) {
            game.setDeveloper(developer);
        }
        if (releaseDate != null) {
            game.setReleaseDate(releaseDate);
        }
        return null;
    }

    // ---------- helpers ----------

    private boolean isAdmin(User user) {
        return user != null && user.isAdmin();
    }

    // Turns null into "" and removes extra spaces.
    private String clean(String text) {
        return text == null ? "" : text.trim();
    }

    private Game findGame(int gameId) {
        for (Game game : catalog.all()) {
            if (game.getGameId() == gameId) {
                return game;
            }
        }
        return null;
    }

    // True if a different game already has this title (ignoring upper/lower case).
    private boolean titleTaken(String title, Game ignore) {
        for (Game game : catalog.all()) {
            if (game != ignore && game.getTitle().equalsIgnoreCase(title)) {
                return true;
            }
        }
        return false;
    }
}