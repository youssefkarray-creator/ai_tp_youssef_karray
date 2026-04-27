package tp2;

import java.util.*;

public class DFSExplorer {
    private Maze maze;
    private Map<Point, Point> parentMap = new HashMap<>();
    private int exploredNodes = 0;
    private int maxDepth;
    private MazeVisualizer viz;

    public DFSExplorer(Maze maze, int maxDepth, MazeVisualizer viz) {
        this.maze     = maze;
        this.maxDepth = maxDepth;
        this.viz      = viz;
    }

    public boolean search() throws InterruptedException {
        Point start = maze.findStart();
        Point goal  = maze.findGoal();
        if (start == null || goal == null) return false;

        Stack<Point> stack = new Stack<>();
        Map<Point, Integer> depthMap = new HashMap<>();

        stack.push(start);
        depthMap.put(start, 0);

        while (!stack.isEmpty()) {
            Point current    = stack.pop();
            int currentDepth = depthMap.get(current);
            exploredNodes++;

            // animate visited node (skip S and G cells)
            if (viz != null) {
                maze.markVisited(current);
                viz.refresh();
                Thread.sleep(30);
            }

            if (current.equals(goal)) {
                reconstructPath(goal);
                if (viz != null) viz.refresh();
                return true;
            }

            if (currentDepth < maxDepth) {
                Point[] neighbors = {
                    new Point(current.row - 1, current.col),
                    new Point(current.row + 1, current.col),
                    new Point(current.row, current.col - 1),
                    new Point(current.row, current.col + 1)
                };

                for (Point neighbor : neighbors) {
                    if (maze.isInside(neighbor)
                            && maze.isFree(neighbor)
                            && depthMap.getOrDefault(neighbor, Integer.MAX_VALUE) > currentDepth + 1) {
                        parentMap.put(neighbor, current);
                        depthMap.put(neighbor, currentDepth + 1);
                        stack.push(neighbor);
                    }
                }
            }
        }
        return false;
    }

    private void reconstructPath(Point goal) {
        Point current = goal;
        while (parentMap.containsKey(current)) {
            current = parentMap.get(current);
            maze.markPath(current);
        }
    }

    public int getExploredNodes() {
        return exploredNodes;
    }
}
