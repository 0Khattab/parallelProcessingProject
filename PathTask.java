import java.util.concurrent.Callable;

public class PathTask implements Callable<Path> {
    private final PathRequest request;
    private final PathFinder finder = new BFSPathFinder();

    public PathTask(PathRequest request) {
        this.request = request;
    }

    @Override
    public Path call() {
        return finder.findPath(request);
    }
}
