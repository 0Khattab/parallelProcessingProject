import java.util.*;
import java.util.concurrent.*;

public class ParallelPathfindingEngine {
    private final ExecutorService pool;
    public ParallelPathfindingEngine(int threads) {
        pool = Executors.newFixedThreadPool(threads);
    }
    public List<Path> runParallel(List<PathRequest> requests) {
        List<Future<Path>> futures = new ArrayList<>();

        for (PathRequest req : requests) {
            futures.add(pool.submit(new PathTask(req)));
        }

        List<Path> results = new ArrayList<>();
        for (Future<Path> f : futures) {
            try {
                results.add(f.get());
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }
        pool.shutdown();
        return results;
    }

}
