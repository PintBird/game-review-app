package lootbox;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTimeoutPreemptively;
import static org.junit.jupiter.api.Assertions.assertTrue;

class Nfr2FallbackPerformanceTest {

    private static final long MAX_FALLBACK_MILLIS = 500L;
    private GameSearchService searchService;

    @BeforeEach
    void setUp() {
        searchService = new GameSearchService();
    }

    @Test
    void fallbackListDisplaysWithin500MsForUnmatchedQuery() {
        String randomQuery = "zxq_nonexistent_game_999";

        List<Game> fallbackGames = assertTimeoutPreemptively(
                Duration.ofMillis(MAX_FALLBACK_MILLIS),
                () -> searchService.searchGames(randomQuery)
        );

        assertNotNull(fallbackGames, "Fallback list should not be null");
        assertFalse(fallbackGames.isEmpty(), "Fallback list should return popular games");
    }

    @Test
    void measuredElapsedTimeStaysUnder500Ms() {
        long startNanos = System.nanoTime();
        List<Game> fallbackGames = searchService.searchGames("@@@random_input@@@");
        long elapsedMillis = Duration.ofNanos(System.nanoTime() - startNanos).toMillis();

        assertNotNull(fallbackGames);
        assertFalse(fallbackGames.isEmpty());
        assertTrue(
                elapsedMillis < MAX_FALLBACK_MILLIS,
                "Expected fallback within 500ms, but took " + elapsedMillis + "ms"
        );
    }
}