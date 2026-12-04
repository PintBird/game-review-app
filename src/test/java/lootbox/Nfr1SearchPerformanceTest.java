package lootbox;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

/**
 * Measures in-memory catalog search performance against a large synthetic catalog.
 *
 * @author Piotr
 */
class Nfr1SearchPerformanceTest {
    private static final int CATALOG_SIZE = 10_000;
    private static final int WARM_UP_ITERATIONS = 25;
    private static final int MEASURED_RUNS = 10;
    private static final long MAX_RUN_MILLIS = 300;

    private static GameCatalog catalog;

    @BeforeAll
    static void createSyntheticCatalog() {
        catalog = new GameCatalog();
        for (int i = 0; i < CATALOG_SIZE; i++) {
            catalog.addGame("Game " + i, "Synthetic game", "Synthetic", "Test Studio",
                    LocalDate.of(2020, 1, 1));
        }
    }

    @Test
    void searchForSpecificGameCompletesWithinNfr1Limit() {
        measureSearch("Game 9999", 1);
    }

    @Test
    void searchForCommonTermCompletesWithinNfr1Limit() {
        measureSearch("Game", CATALOG_SIZE);
    }

    @Test
    void searchForMissingGameCompletesWithinNfr1Limit() {
        measureSearch("zzzz-no-such-game", 0);
    }

    private void measureSearch(String query, int expectedResultCount) {
        for (int i = 0; i < WARM_UP_ITERATIONS; i++) {
            assertEquals(expectedResultCount, catalog.searchGame(query).size());
        }

        long totalNanos = 0;
        long maxNanos = 0;
        for (int i = 0; i < MEASURED_RUNS; i++) {
            long startNanos = System.nanoTime();
            List<Game> results = catalog.searchGame(query);
            long elapsedNanos = System.nanoTime() - startNanos;

            assertEquals(expectedResultCount, results.size());
            assertTrue(elapsedNanos < MAX_RUN_MILLIS * 1_000_000,
                    () -> "Search for '" + query + "' took "
                            + elapsedNanos / 1_000_000.0 + " ms; limit is "
                            + MAX_RUN_MILLIS + " ms");
            totalNanos += elapsedNanos;
            maxNanos = Math.max(maxNanos, elapsedNanos);
        }

        double averageMillis = totalNanos / (double) MEASURED_RUNS / 1_000_000.0;
        long maxMillis = (long) Math.ceil(maxNanos / 1_000_000.0);
        System.out.printf("NFR1 [%s]: %d runs, avg %.1f ms, max %d ms%n",
                query, MEASURED_RUNS, averageMillis, maxMillis);
    }
}
