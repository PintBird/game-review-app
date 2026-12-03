package lootbox;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

// Keeps the list of all games and lets the user search them.
public class GameCatalog {

    private ArrayList<Game> games = new ArrayList<>();
    private int nextGameId = 1;
    private final GameSearchService searchService = new GameSearchService();

    // Adds a new game to the catalog and returns it.
    public Game addGame(String title, String description, String genre, String developer, LocalDate releaseDate) {
        return addGame(title, description, genre, developer, releaseDate, "");
    }

    public Game addGame(String title, String description, String genre, String developer,
            LocalDate releaseDate, String platforms) {
        Game game = new Game(nextGameId, title, description, genre, developer, releaseDate, platforms);
        nextGameId++;
        games.add(game);
        return game;
    }

    // Returns a copy of every game.
    public List<Game> all() {
        return new ArrayList<>(games);
    }

    public Game findById(int gameId) {
        for (Game game : games) {
            if (game.getGameId() == gameId) {
                return game;
            }
        }
        return null;
    }

    // SEARCH: returns every game whose title contains the text from the search box.
    // - "cup" finds "Cuphead" (it only has to contain the text)
    // - upper/lower case does not matter
    // - an empty search returns all games
    // - if nothing matches, the list is empty
    public List<Game> searchGame(String text) {
        return searchService.search(all(), text);
    }

    // ---------- extra methods that Main.java uses ----------

    // All the different genres, with no repeats.
    public List<String> genres() {
        List<String> genres = new ArrayList<>();
        for (Game game : games) {
            if (!genres.contains(game.getGenre())) {
                genres.add(game.getGenre());
            }
        }
        Collections.sort(genres);
        return genres;
    }

    // All the games in one genre.
    public List<Game> byGenre(String genre) {
        List<Game> results = new ArrayList<>();
        for (Game game : games) {
            if (game.getGenre().equalsIgnoreCase(genre)) {
                results.add(game);
            }
        }
        return results;
    }

    // The games with the most reviews (first 'count' of them).
    public List<Game> trending(int count) {
        List<Game> sorted = new ArrayList<>(games);
        sorted.sort((a, b) -> b.getReviewCount() - a.getReviewCount());
        return firstN(sorted, count);
    }

    // The most recently released games (first 'count' of them).
    public List<Game> newlyReleased(int count) {
        List<Game> sorted = new ArrayList<>(games);
        sorted.sort((a, b) -> {
            if (a.getReleaseDate() == null) return b.getReleaseDate() == null ? 0 : 1;
            if (b.getReleaseDate() == null) return -1;
            return b.getReleaseDate().compareTo(a.getReleaseDate());
        });
        return firstN(sorted, count);
    }

    // Trending games first, then the newest releases, with no repeats.
    // Returns at most 'count' games.
    public List<Game> trendingAndNew(int count) {
        List<Game> results = new ArrayList<>();
        for (Game game : trending(count)) {
            if (!results.contains(game)) {
                results.add(game);
            }
        }
        for (Game game : newlyReleased(count)) {
            if (results.size() >= count) {
                break;
            }
            if (!results.contains(game)) {
                results.add(game);
            }
        }
        return results;
    }

    // Returns only the first 'count' items of a list.
    private List<Game> firstN(List<Game> list, int count) {
        if (list.size() <= count) {
            return list;
        }
        return new ArrayList<>(list.subList(0, count));
    }
}