import java.util.*;

public class BFSPathFinder implements PathFinder {

    @Override
    public Path findPath(PathRequest request) {
        Grid grid = request.grid;
        Cell start = request.start;
        Cell goal = request.goal;

        Queue<Cell> queue = new LinkedList<>();
        Map<Cell, Cell> parent = new HashMap<>();
        Set<Cell> visited = new HashSet<>();

        queue.add(start);
        visited.add(start);

        while (!queue.isEmpty()) {
            Cell current = queue.poll();

            if (current.equals(goal)) {
                return buildPath(parent, start, goal);
            }

            for (Cell neighbor : grid.getNeighbors(current)) {
                if (!visited.contains(neighbor)) {
                    visited.add(neighbor);
                    parent.put(neighbor, current);
                    queue.add(neighbor);
                }
            }
        }

        return new Path(new ArrayList<>());
    }

    private Path buildPath(Map<Cell, Cell> parent, Cell start, Cell goal) {
        List<Cell> result = new ArrayList<>();
        Cell step = goal;

        while (!step.equals(start)) {
            result.add(step);
            step = parent.get(step);
        }

        result.add(start);
        Collections.reverse(result);
        return new Path(result);
    }
}
