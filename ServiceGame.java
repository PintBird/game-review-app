import java.time.Duration;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;

public class SearchService {
    private static final long FALLBACK_TIMEOUT_MS = 350; // Leaves margin under 500 ms
    private final PrimarySearchClient primaryClient;
    private final List<String> fallbackList;

    public SearchService(PrimarySearchClient primaryClient, List<String> initialFallback) {
        this.primaryClient = primaryClient;
        this.fallbackList = List.copyOf(initialFallback);
    }

    public SearchResult search(String query) {
        long startNs = System.nanoTime();

        try {
            List<String> results = CompletableFuture
                .supplyAsync(() -> primaryClient.search(query))
                .get(FALLBACK_TIMEOUT_MS, TimeUnit.MILLISECONDS);

            long elapsedMs = Duration.ofNanos(System.nanoTime() - startNs).toMillis();
            return new SearchResult(results, false, elapsedMs);
        } catch (Exception ex) {
            long elapsedMs = Duration.ofNanos(System.nanoTime() - startNs).toMillis();
            return new SearchResult(fallbackList, true, elapsedMs);
        }
    }

    public record SearchResult(List<String> items, boolean usedFallback, long elapsedMs) {}

    public interface PrimarySearchClient {
        List<String> search(String query);
    }
}