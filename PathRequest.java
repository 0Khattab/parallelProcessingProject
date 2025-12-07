public class PathRequest {
    public final Grid grid;
    public final Cell start;
    public final Cell goal;

    public PathRequest(Grid grid, Cell start, Cell goal) {
        this.grid = grid;
        this.start = start;
        this.goal = goal;
    }
}
