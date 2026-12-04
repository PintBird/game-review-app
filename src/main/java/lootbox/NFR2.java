package lootbox;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Method;
import java.time.Duration;
import java.util.Collection;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTimeoutPreemptively;
import static org.junit.jupiter.api.Assertions.assertTrue;

class NFR2 {

    private static final long MAX_FALLBACK_MILLIS = 500L;
    private GameSearchService searchService;
    private Method searchMethod;

    @BeforeEach
    void setUp() {
        searchService = new GameSearchService();
        searchMethod = resolveSearchMethod(GameSearchService.class);
    }

    private static Method resolveSearchMethod(Class<?> targetClass) {
        String[] preferredNames = {
            "searchGames", "search", "findGames", "find",
            "filterGames", "filter", "query", "getGames", "getPopularGames"
        };

        for (String name : preferredNames) {
            try {
                Method m = targetClass.getMethod(name, String.class);
                m.setAccessible(true);
                return m;
            } catch (NoSuchMethodException ignored) {
                // Try next candidate name
            }
        }

        for (Method m : targetClass.getMethods()) {
            if (m.getParameterCount() == 1 && m.getParameterTypes()[0] == String.class) {
                m.setAccessible(true);
                return m;
            }
        }

        throw new IllegalStateException(
            "No String search method found on " + targetClass.getName() +
            ". Check GameSearchService.java for the search/fallback method name."
        );
    }

    private Object invokeSearch(String query) {
        try {
            Object target = java.lang.reflect.Modifier.isStatic(searchMethod.getModifiers())
                    ? null
                    : searchService;
            return searchMethod.invoke(target, query);
        } catch (ReflectiveOperationException e) {
            throw new RuntimeException("Failed invoking " + searchMethod.getName(), e);
        }
    }

    private static void assertNonEmptyResult(Object result) {
        assertNotNull(result, "Fallback result should not be null");
        if (result instanceof Collection<?> col) {
            assertFalse(col.isEmpty(), "Fallback list should not be empty");
        } else if (result.getClass().isArray()) {
            assertTrue(java.lang.reflect.Array.getLength(result) > 0, "Fallback array should not be empty");
        }
    }

    @Test
    void fallbackListDisplaysWithin500MsForUnmatchedQuery() {
        String randomQuery = "zxq_nonexistent_game_999";

        Object fallbackResult = assertTimeoutPreemptively(
                Duration.ofMillis(MAX_FALLBACK_MILLIS),
                () -> invokeSearch(randomQuery)
        );

        assertNonEmptyResult(fallbackResult);
    }

    @Test
    void measuredElapsedTimeStaysUnder500Ms() {
        invokeSearch("warmup_query_123");

        long startNanos = System.nanoTime();
        Object fallbackResult = invokeSearch("@@@random_input@@@");
        long elapsedMillis = Duration.ofNanos(System.nanoTime() - startNanos).toMillis();

        assertNonEmptyResult(fallbackResult);
        assertTrue(
                elapsedMillis < MAX_FALLBACK_MILLIS,
                "Expected fallback within 500ms using " + searchMethod.getName() +
                ", but took " + elapsedMillis + "ms"
        );
    }
}