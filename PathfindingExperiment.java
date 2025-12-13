import java.io.FileWriter;
import java.io.IOException;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class PathfindingExperiment {

    private final Random rng = new Random();

    private final int[] requestCounts = {20, 100, 500, 1000};
    private final int[] threadCounts  = {1, 2, 4, 8};
    private final int trials = 5;
    private final int warmupRuns = 3;

    // Grid parameters (we keep them here!)
    private final int gridRows = 20;
    private final int gridCols = 20;
    private final double obstacleProb = 0.25;

    public void runExperiment() {

        System.out.println("===== Random Grid Pathfinding Experiment =====\n");

        // ---------------- WARMUP ----------------
        System.out.println("Warming up JVM...");
        for (int i = 0; i < warmupRuns; i++) {
            int[][] warmMap = generateRandomGrid(gridRows, gridCols, obstacleProb);
            Grid warmGrid = new Grid(warmMap);
            List<PathRequest> warmReqs = buildRequests(warmGrid, 50);
            new SequentialPathfindingEngine().runSequential(warmReqs);
            ParallelPathfindingEngine eng = new ParallelPathfindingEngine(4);
            eng.runParallel(warmReqs);
            tryShutdownIfExists(eng);
        }
        System.out.println("Warmup complete.\n");

        // --------------- CSV OUTPUT ----------------
        String csvFile = "results.csv";

        try (FileWriter fw = new FileWriter(csvFile)) {

            fw.write("requestCount,threads,avgSeqMs,avgParMs,speedup,rows,cols,obstacleProb\n");

            System.out.printf("%-12s %-8s %-12s %-12s %-9s %-10s%n",
                    "Requests", "Threads", "Seq(ms)", "Par(ms)", "Speedup", "Grid");

            System.out.println("-------------------------------------------------------------------");

            // ------------------ EXPERIMENT -------------------
            for (int reqCount : requestCounts) {

                // Generate a new random grid for this experiment
                int[][] rndMap = generateRandomGrid(gridRows, gridCols, obstacleProb);
                Grid grid = new Grid(rndMap);

                System.out.println("New grid generated (" + gridRows + "x" + gridCols + ")");

                List<PathRequest> requests = buildRequests(grid, reqCount);

                double seqAvg = timeSequential(requests, trials);

                for (int threads : threadCounts) {
                    double parAvg = timeParallel(requests, threads, trials);
                    double speedup = seqAvg / parAvg;

                    System.out.printf(
                            "%-12d %-8d %-12.3f %-12.3f %-9.3f %-10s%n",
                            reqCount, threads, seqAvg, parAvg, speedup,
                            gridRows + "x" + gridCols
                    );

                    fw.write(String.format(
                            "%d,%d,%.6f,%.6f,%.6f,%d,%d,%.3f\n",
                            reqCount, threads, seqAvg, parAvg, speedup,
                            gridRows, gridCols, obstacleProb
                    ));
                }

                System.out.println();
            }

            System.out.println("Results saved to results.csv");

        } catch (IOException e) {
            System.err.println("CSV write error: " + e.getMessage());
        }
    }

    /** Random grid generator */
    private int[][] generateRandomGrid(int rows, int cols, double prob) {
        int[][] map = new int[rows][cols];

        for (int r = 0; r < rows; r++)
            for (int c = 0; c < cols; c++)
                map[r][c] = (rng.nextDouble() < prob) ? 1 : 0;

        // Ensure start + end are walkable
        map[0][0] = 0;
        map[rows - 1][cols - 1] = 0;

        return map;
    }

    /** Build N identical requests: start=(0,0), goal=(rows-1, cols-1) */
    private List<PathRequest> buildRequests(Grid grid, int count) {
        List<PathRequest> reqs = new ArrayList<>();
        Cell start = new Cell(0, 0);
        Cell goal  = new Cell(gridRows - 1, gridCols - 1);

        for (int i = 0; i < count; i++)
            reqs.add(new PathRequest(grid, start, goal));

        return reqs;
    }

    private double timeSequential(List<PathRequest> reqs, int trials) {
        long total = 0;
        for (int t = 0; t < trials; t++) {
            SequentialPathfindingEngine e = new SequentialPathfindingEngine();
            long start = System.nanoTime();
            e.runSequential(reqs);
            long end = System.nanoTime();
            total += (end - start);
        }
        return (total / (double) trials) / 1_000_000.0;
    }

    private double timeParallel(List<PathRequest> reqs, int threads, int trials) {
        long total = 0;
        for (int t = 0; t < trials; t++) {
            ParallelPathfindingEngine e = new ParallelPathfindingEngine(threads);
            long start = System.nanoTime();
            e.runParallel(reqs);
            long end = System.nanoTime();
            tryShutdownIfExists(e);
            total += (end - start);
        }
        return (total / (double) trials) / 1_000_000.0;
    }

    /** Reflection shutdown support */
    private void tryShutdownIfExists(Object engine) {
        try {
            Method m = engine.getClass().getMethod("shutdown");
            m.invoke(engine);
        } catch (NoSuchMethodException ignored) {
        } catch (IllegalAccessException | InvocationTargetException e) {
            System.err.println("shutdown() failed: " + e.getMessage());
        }
    }

    public static void main(String[] args) {
        new PathfindingExperiment().runExperiment();
    }
}
