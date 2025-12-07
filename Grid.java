import java.util.ArrayList;
import java.util.List;

public class Grid {
    private final int rows;
    private final int columns;
    private final int[][] grid;

    public Grid(int[][] grid) {
        this.rows = grid.length;
        this.columns = grid[0].length;
        this.grid = grid;
    }

    public boolean isSafe(int r, int c) {
        return r >= 0 && r < rows &&
                c >= 0 && c < columns &&
                grid[r][c] == 0;
    }

    public boolean isSafe(Cell cell) {
        return isSafe(cell.getRow(), cell.getColumn());
    }

    public List<Cell> getNeighbors(Cell cell) {
        List<Cell> neighbors = new ArrayList<>();
        int r = cell.getRow();
        int c = cell.getColumn();

        if (isSafe(r - 1, c)) neighbors.add(new Cell(r - 1, c)); // Up
        if (isSafe(r + 1, c)) neighbors.add(new Cell(r + 1, c)); // Down
        if (isSafe(r, c - 1)) neighbors.add(new Cell(r, c - 1)); // Left
        if (isSafe(r, c + 1)) neighbors.add(new Cell(r, c + 1)); // Right

        return neighbors;
    }
}
