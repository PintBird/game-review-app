package lootbox;

import java.net.URI;
import java.time.LocalDate;
import java.util.*;

public class Game {
    private final int gameId;
    private String title, description, genre, developer;
    private String platforms = "";
    private LocalDate releaseDate;
    private float overallRating;
    private final List<Review> reviews = new ArrayList<>();
    private String coverImageUrl;

    public Game(int gameId, String title, String description, String genre, String developer, LocalDate releaseDate) {
        this(gameId, title, description, genre, developer, releaseDate, "");
    }

    public Game(int gameId, String title, String description, String genre, String developer,
            LocalDate releaseDate, String platforms) {
        this.gameId = gameId; this.title = title; this.description = description;
        this.genre = genre; this.developer = developer; this.releaseDate = releaseDate;
        setPlatforms(platforms);
    }

    public void addReview(Review r) { reviews.add(r); updateOverallRating(); }

    /** FR6: reviews in descending order of net votes. Re-sorts on every call. */
    public List<Review> getReviewsByVotes() {
        List<Review> sorted = new ArrayList<>(reviews);
        sorted.sort(Comparator.comparingInt(Review::getVoteCount).reversed()
                .thenComparingInt(Review::getReviewId));
        return sorted;
    }

    public float updateOverallRating() {
        overallRating = reviews.isEmpty() ? 0f
                : (float) reviews.stream().mapToInt(Review::getScore).average().orElse(0);
        return overallRating;
    }

    public String displayDetails() {
        return String.format("%s  [%s]%n%s%nDeveloper: %s | Released: %s | Rating: %s (%d reviews)",
                title, genre, description, developer, releaseDate == null ? "TBA" : releaseDate,
                reviews.isEmpty() ? "n/a" : String.format("%.1f/5", overallRating), reviews.size());
    }

    public int getGameId() { return gameId; }
    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public String getGenre() { return genre; }
    public String getDeveloper() { return developer; }
    public String getPlatforms() { return platforms; }
    public LocalDate getReleaseDate() { return releaseDate; }
    public float getOverallRating() { return overallRating; }
    public int getReviewCount() { return reviews.size(); }

    public void setTitle(String v) { title = v; }
    public void setDescription(String v) { description = v; }
    public void setGenre(String v) { genre = v; }
    public void setDeveloper(String v) { developer = v; }
    public void setPlatforms(String v) { platforms = v == null ? "" : v.trim(); }
    public void setReleaseDate(LocalDate v) { releaseDate = v; }
    public String getCoverImageUrl() { return coverImageUrl; }
    public void setCoverImageUrl(String value) {
        coverImageUrl = normalizeCoverImageUrl(value);
    }
    public String getCoverUrl() { return getCoverImageUrl(); }
    public void setCoverUrl(String value) { setCoverImageUrl(value); }

    static String normalizeCoverImageUrl(String value) {
        if (value == null || value.trim().isEmpty()) {
            return null;
        }
        try {
            URI uri = URI.create(value.trim());
            String scheme = uri.getScheme();
            if (uri.getHost() == null || scheme == null
                    || (!scheme.equalsIgnoreCase("http") && !scheme.equalsIgnoreCase("https"))) {
                return null;
            }
            return uri.toASCIIString();
        } catch (IllegalArgumentException exception) {
            return null;
        }
    }
}