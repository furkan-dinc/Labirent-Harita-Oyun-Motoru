package algorithms;

import datastructures.MinHeap;
import model.Cell;
import model.MazeGrid;
import java.util.Random;

// Randomized Prim Algoritması ile rastgele labirent üretimi
public class MazeGenerator {
    public static MazeGrid generatePrimMaze(int rows, int cols, String mapName) {
        MazeGrid maze = new MazeGrid(99, mapName, rows, cols, 0, 0, rows - 1, cols - 1);
        Random rand = new Random();

        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                maze.grid[r][c] = new Cell(r, c, Cell.WALL);
            }
        }

        boolean[][] inMaze = new boolean[rows][cols];
        MinHeap<int[]> frontier = new MinHeap<>(rows * cols);

        maze.grid[0][0].type = Cell.PATH;
        inMaze[0][0] = true;
        addFrontiers(0, 0, rows, cols, inMaze, frontier, rand);

        while (!frontier.isEmpty()) {
            int[] curr = frontier.extractMin();
            int r = curr[0], c = curr[1], pr = curr[2], pc = curr[3];

            if (!inMaze[r][c]) {
                inMaze[r][c] = true;
                // Aradaki duvarı ve hedef hücreyi aç
                int midR = (r + pr) / 2;
                int midC = (c + pc) / 2;
                maze.grid[midR][midC].type = (rand.nextInt(10) == 0) ? Cell.SWAMP : Cell.PATH;
                maze.grid[r][c].type = (rand.nextInt(10) == 0) ? Cell.SWAMP : Cell.PATH;

                addFrontiers(r, c, rows, cols, inMaze, frontier, rand);
            }
        }

        // Çıkış hücresinin açık olduğundan ve ulaşılabilirliğinden emin ol
        maze.grid[rows - 1][cols - 1].type = Cell.PATH;
        if (rows > 1) maze.grid[rows - 2][cols - 1].type = Cell.PATH;
        if (cols > 1) maze.grid[rows - 1][cols - 2].type = Cell.PATH;
        maze.grid[0][0].type = Cell.PATH;

        return maze;
    }

    private static void addFrontiers(int r, int c, int rows, int cols,
                                     boolean[][] inMaze, MinHeap<int[]> frontier, Random rand) {
        int[][] dirs = {{-2, 0}, {2, 0}, {0, -2}, {0, 2}};
        for (int[] d : dirs) {
            int nr = r + d[0];
            int nc = c + d[1];
            if (nr >= 0 && nr < rows && nc >= 0 && nc < cols && !inMaze[nr][nc]) {
                frontier.insert(new int[]{nr, nc, r, c}, rand.nextInt(1000));
            }
        }
    }
}
