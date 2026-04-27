package tp2;

public class Maze {
    private char[][] grid;
    private int rows;
    private int cols;

    public Maze(char[][] grid) {
        this.grid = grid;
        this.rows = grid.length;
        this.cols = grid[0].length;
    }

    public char getCell(Point p) {
        return grid[p.row][p.col];
    }

    public boolean isInside(Point p) {
        return p.row >= 0 && p.row < rows && p.col >= 0 && p.col < cols;
    }

    // 'S' excluded intentionally — start is pushed directly, not via isFree()
    public boolean isFree(Point p) {
        return getCell(p) == '.' || getCell(p) == 'G';
    }

    public void markPath(Point p) {
        if (grid[p.row][p.col] == '.') grid[p.row][p.col] = '*';
    }

    public void markVisited(Point p) {
        if (grid[p.row][p.col] == '.') grid[p.row][p.col] = 'o';
    }

    public void display() {
        for (int i = 0; i < rows; i++) {
            for (int j = 0; j < cols; j++) {
                System.out.print(grid[i][j]);
            }
            System.out.println();
        }
    }

    public Point findStart() {
        for (int i = 0; i < rows; i++)
            for (int j = 0; j < cols; j++)
                if (grid[i][j] == 'S') return new Point(i, j);
        return null;
    }

    public Point findGoal() {
        for (int i = 0; i < rows; i++)
            for (int j = 0; j < cols; j++)
                if (grid[i][j] == 'G') return new Point(i, j);
        return null;
    }
}