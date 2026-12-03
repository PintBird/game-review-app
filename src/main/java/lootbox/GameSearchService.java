package lootbox;

import java.awt.Color;
import java.awt.GradientPaint;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import javax.imageio.ImageIO;

// Case-insensitive game search & ranking, with asynchronous RAWG cover loading.
public class GameSearchService {
    private static final String RAWG_GAMES_URL = "https://api.rawg.io/api/games";
    private static final BufferedImage FALLBACK_COVER = loadFallbackCover();
    private static final HttpClient HTTP_CLIENT = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(8))
            .followRedirects(HttpClient.Redirect.NORMAL)
            .build();

    private final String rawgApiKey = readApiKey();
    private final ExecutorService imageExecutor = Executors.newFixedThreadPool(3, runnable -> {
        Thread thread = new Thread(runnable, "rawg-cover-loader");
        thread.setDaemon(true);
        return thread;
    });
    private final ConcurrentMap<Game, CompletableFuture<BufferedImage>> coverImages =
            new ConcurrentHashMap<>();

    public void requestCoverImage(Game game, Runnable onLoaded) {
        CompletableFuture<BufferedImage> image = coverImages.computeIfAbsent(game,
                requestedGame -> CompletableFuture.supplyAsync(
                        () -> downloadCoverImage(requestedGame), imageExecutor));
        image.whenComplete((loadedImage, failure) -> onLoaded.run());
    }

    public BufferedImage getCoverImage(Game game) {
        BufferedImage image = getLoadedCoverImage(game);
        return image == null ? FALLBACK_COVER : image;
    }

    public BufferedImage getLoadedCoverImage(Game game) {
        CompletableFuture<BufferedImage> image = coverImages.get(game);
        if (image == null || !image.isDone()) {
            return null;
        }
        try {
            BufferedImage loaded = image.getNow(FALLBACK_COVER);
            return loaded == FALLBACK_COVER ? null : loaded;
        } catch (CompletionException exception) {
            return null;
        }
    }

    private BufferedImage downloadCoverImage(Game game) {
        try {
            String imageUrl = game.getCoverImageUrl();
            if (imageUrl == null) {
                imageUrl = fetchCoverImageUrl(game.getTitle());
                game.setCoverImageUrl(imageUrl);
            }
            if (game.getCoverImageUrl() == null) {
                return FALLBACK_COVER;
            }

            URI imageUri = URI.create(game.getCoverImageUrl());
            HttpRequest request = HttpRequest.newBuilder(imageUri)
                    .timeout(Duration.ofSeconds(12))
                    .header("User-Agent", "LootBox game-review-app")
                    .GET()
                    .build();
            HttpResponse<byte[]> response = HTTP_CLIENT.send(request,
                    HttpResponse.BodyHandlers.ofByteArray());
            if (response.statusCode() < 200 || response.statusCode() >= 300) {
                return FALLBACK_COVER;
            }
            BufferedImage image = ImageIO.read(new ByteArrayInputStream(response.body()));
            return image == null ? FALLBACK_COVER : image;
        } catch (IOException exception) {
            return FALLBACK_COVER;
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            return FALLBACK_COVER;
        } catch (IllegalArgumentException exception) {
            return FALLBACK_COVER;
        }
    }

    private String fetchCoverImageUrl(String gameTitle) throws IOException, InterruptedException {
        if (rawgApiKey == null || rawgApiKey.isEmpty()) {
            return null;
        }
        String searchTitle = gameTitle.replaceFirst("(?i)\\s*\\(2026\\)$", "");
        String query = "key=" + URLEncoder.encode(rawgApiKey, StandardCharsets.UTF_8)
                + "&search=" + URLEncoder.encode(searchTitle, StandardCharsets.UTF_8)
                + "&page_size=1";
        URI uri = URI.create(RAWG_GAMES_URL + "?" + query);
        HttpRequest request = HttpRequest.newBuilder(uri)
                .timeout(Duration.ofSeconds(12))
                .header("Accept", "application/json")
                .GET()
                .build();
        HttpResponse<String> response = HTTP_CLIENT.send(request,
                HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
        if (response.statusCode() < 200 || response.statusCode() >= 300) {
            return null;
        }
        return parseBackgroundImage(response.body());
    }

    static String parseBackgroundImage(String json) {
        if (json == null) {
            return null;
        }
        int cursor = 0;
        while (cursor < json.length()) {
            if (json.charAt(cursor) != '"') {
                cursor++;
                continue;
            }
            ParsedJsonString token = parseJsonString(json, cursor);
            if (token == null) {
                return null;
            }
            int valueStart = skipWhitespace(json, token.nextIndex);
            if ("background_image".equals(token.value)
                    && valueStart < json.length() && json.charAt(valueStart) == ':') {
                int imageStart = skipWhitespace(json, valueStart + 1);
                if (imageStart >= json.length() || json.charAt(imageStart) != '"') {
                    return null;
                }
                ParsedJsonString image = parseJsonString(json, imageStart);
                if (image == null) {
                    return null;
                }
                return Game.normalizeCoverImageUrl(image.value);
            }
            cursor = token.nextIndex;
        }
        return null;
    }

    private static ParsedJsonString parseJsonString(String json, int start) {
        StringBuilder value = new StringBuilder();
        for (int i = start + 1; i < json.length(); i++) {
            char current = json.charAt(i);
            if (current == '"') {
                return new ParsedJsonString(value.toString(), i + 1);
            }
            if (current != '\\') {
                value.append(current);
                continue;
            }
            if (++i >= json.length()) {
                return null;
            }
            char escaped = json.charAt(i);
            switch (escaped) {
                case '"': value.append('"'); break;
                case '\\': value.append('\\'); break;
                case '/': value.append('/'); break;
                case 'b': value.append('\b'); break;
                case 'f': value.append('\f'); break;
                case 'n': value.append('\n'); break;
                case 'r': value.append('\r'); break;
                case 't': value.append('\t'); break;
                case 'u':
                    if (i + 4 >= json.length()) {
                        return null;
                    }
                    try {
                        value.append((char) Integer.parseInt(json.substring(i + 1, i + 5), 16));
                    } catch (NumberFormatException exception) {
                        return null;
                    }
                    i += 4;
                    break;
                default: return null;
            }
        }
        return null;
    }

    private static int skipWhitespace(String text, int start) {
        int cursor = start;
        while (cursor < text.length() && Character.isWhitespace(text.charAt(cursor))) {
            cursor++;
        }
        return cursor;
    }

    private static String readApiKey() {
        String environmentKey = System.getenv("RAWG_API_KEY");
        if (environmentKey != null && !environmentKey.trim().isEmpty()) {
            return environmentKey.trim();
        }

        Path envFile = Path.of(".env");
        if (!Files.isRegularFile(envFile)) {
            return null;
        }
        try {
            for (String line : Files.readAllLines(envFile, StandardCharsets.UTF_8)) {
                String setting = line.trim();
                if (setting.startsWith("export ")) {
                    setting = setting.substring("export ".length()).trim();
                }
                int separator = setting.indexOf('=');
                if (separator < 0 || !"RAWG_API_KEY".equals(setting.substring(0, separator).trim())) {
                    continue;
                }
                String value = setting.substring(separator + 1).trim();
                if (value.length() >= 2
                        && ((value.startsWith("\"") && value.endsWith("\""))
                        || (value.startsWith("'") && value.endsWith("'")))) {
                    value = value.substring(1, value.length() - 1);
                } else {
                    int comment = value.indexOf(" #");
                    if (comment >= 0) {
                        value = value.substring(0, comment).trim();
                    }
                }
                return value.isEmpty() ? null : value;
            }
        } catch (IOException exception) {
            return null;
        }
        return null;
    }

    private static BufferedImage loadFallbackCover() {
        try (InputStream resource = GameSearchService.class
                .getResourceAsStream("/lootbox/game-cover-fallback.png")) {
            if (resource != null) {
                BufferedImage image = ImageIO.read(resource);
                if (image != null) {
                    return image;
                }
            }
        } catch (IOException exception) {
            // Fall through to the source-tree copy and then the generated fallback.
        }
        Path sourceFile = Path.of("src", "main", "resources", "lootbox", "game-cover-fallback.png");
        try {
            if (Files.isRegularFile(sourceFile)) {
                BufferedImage image = ImageIO.read(sourceFile.toFile());
                if (image != null) {
                    return image;
                }
            }
        } catch (IOException exception) {
            // Use the generated fallback when the packaged image cannot be read.
        }
        BufferedImage fallback = new BufferedImage(300, 450, BufferedImage.TYPE_INT_RGB);
        Graphics2D graphics = fallback.createGraphics();
        graphics.setPaint(new GradientPaint(0, 0, new Color(48, 42, 99),
                300, 450, new Color(255, 91, 98)));
        graphics.fillRect(0, 0, fallback.getWidth(), fallback.getHeight());
        graphics.dispose();
        return fallback;
    }

    private static final class ParsedJsonString {
        private final String value;
        private final int nextIndex;

        private ParsedJsonString(String value, int nextIndex) {
            this.value = value;
            this.nextIndex = nextIndex;
        }
    }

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

    public List<Game> popularGames(List<Game> catalog, int count) {
        if (count <= 0) return List.of();

        List<Game> sorted = new ArrayList<>(catalog);
        sorted.sort((a, b) -> {
            int reviews = Integer.compare(b.getReviewCount(), a.getReviewCount());
            if (reviews != 0) return reviews;
            int rating = Float.compare(b.getOverallRating(), a.getOverallRating());
            if (rating != 0) return rating;
            return a.getTitle().compareToIgnoreCase(b.getTitle());
        });
        if (sorted.size() <= count) return sorted;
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
