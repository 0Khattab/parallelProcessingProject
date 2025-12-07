import java.util.*;

public class PathfindingExperiment {

    public void runExperiment() {
        int[][] map = {
                {0,0,0,0,1},
                {1,1,0,1,0},
                {0,0,0,0,0},
                {0,1,1,1,0},
                {0,0,0,0,0}
        };

        Grid grid = new Grid(map);

        List<PathRequest> requests = new ArrayList<>();
        for (int i = 0; i < 20; i++) {
            requests.add(new PathRequest(grid, new Cell(0, 0), new Cell(4, 4)));
        }
        long t1 = System.nanoTime();
        List<Path> seq = new SequentialPathfindingEngine().runSequential(requests);
        long t2 = System.nanoTime();
        long seqTime = t2 - t1;

        ParallelPathfindingEngine engine = new ParallelPathfindingEngine(4);

        long t3 = System.nanoTime();
        List<Path> par = engine.runParallel(requests);
        long t4 = System.nanoTime();
        long parTime = t4 - t3;

        System.out.println("Sequential Time: " + seqTime / 1_000_000.0 + " ms");
        System.out.println("Parallel Time: " + parTime / 1_000_000.0 + " ms");
        System.out.println("Speedup: " + (double) seqTime / parTime);
    }
}
