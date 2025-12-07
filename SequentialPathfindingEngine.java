import java.util.*;

public class SequentialPathfindingEngine {
    public List<Path> runSequential(List<PathRequest> requests) {
        PathFinder finder = new BFSPathFinder();
        List<Path> paths = new ArrayList<>();

        for (PathRequest req : requests) {
            paths.add(finder.findPath(req));
        }

        return paths;
    }
}
