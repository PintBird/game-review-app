package lootbox;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

// Case-insensitive game search & ranking service.
// All methods are pure (no I/O, no Swing, no Threads) — callers decide when / how to invoke.
public class GameSearchService {

    // Return all games matching query (case-insensitive on title/genre/developer/description).
    // Title matches are ranked first, then sorted by how many of the four fields match,
    // then alphabetically by title. An empty query returns all games unchanged.
    public List<Game> search(List<Game> catalog, String query) {
        if (query == null || query.trim().isEmpty()) {
            return new ArrayList<>(catalog);
        }

        String q = query.trim().toLowerCase();

        // Collect matches with a relevance rank (0=title, 1=genre, 2=developer, 3=description)
        // and an alphabetical tiebreaker.
        record Match(Game game, int rank, String titleLower) implements Comparable<Match> {
            @Override public int compareTo(Match other) {
                int r = Integer.compare(this.rank, other.rank);
                if (r != 0) return r;
                return this.titleLower.compareTo(other.titleLower);
            }
        }

        List<Match> matches = new ArrayList<>();
        for (Game g : catalog) {
            boolean titleMatch = g.getTitle().toLowerCase().contains(q);
            boolean genreMatch = g.getGenre() != null && g.getGenre().toLowerCase().contains(q);
            boolean developerMatch = g.getDeveloper() != null && g.getDeveloper().toLowerCase().contains(q);
            boolean descriptionMatch = g.getDescription() != null && g.getDescription().toLowerCase().contains(q);

            if (titleMatch || genreMatch || developerMatch || descriptionMatch) {
                int rank;
                if (titleMatch) rank = 0;
                else if (genreMatch) rank = 1;
                else if (developerMatch) rank = 2;
                else rank = 3; // descriptionMatch
                matches.add(new Match(g, rank, g.getTitle().toLowerCase()));
            }
        }

        // Sort by rank (title first), then alphabetically by title
        matches.sort(Comparator.naturalOrder());

        // Return just the games, preserving original order within each rank group
        List<Game> result = new ArrayList<>(matches.size());
        for (Match m : matches) result.add(m.game());
        return result;
    }

    // Return the top N games from the catalogue, useful for "Popular / Recommended" when search is empty
    public List<Game> recommendations(List<Game> catalog, int count) {
        if (count <= 0) return List.of();

        List<Game> sorted = new ArrayList<>(catalog);
        sorted.sort((a, b) -> Integer.compare(b.getReviewCount(), a.getReviewCount()));

        if (sorted.size() <= count) return new ArrayList<>(sorted);
        return new ArrayList<>(sorted.subList(0, count));
    }

    // Filter by genre (case-insensitive). Returns all games when genre is null/empty.
    public List<Game> byGenre(List<Game> catalog, String genre) {
        if (genre == null || genre.isEmpty()) return new ArrayList<>(catalog);

        String g = genre.trim().toLowerCase();
        List<Game> results = new ArrayList<>();
        for (Game g1 : catalog) {
            if (g1.getGenre() != null && g1.getGenre().toLowerCase().equals(g)) {
                results.add(g1);
            }
        }
        return results;
    }
}
