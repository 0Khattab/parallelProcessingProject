import java.util.List;

public class Path {
    private final List<Cell> cells;

    public Path(List<Cell> cells) {
        this.cells = cells;
    }

    public List<Cell> getCells() {
        return cells;
    }

    @Override
    public String toString() {
        return cells.toString();
    }
}
