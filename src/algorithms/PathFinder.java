package algorithms;

import datastructures.CustomQueue;
import datastructures.CustomStack;
import datastructures.MinHeap;
import model.Cell;
import model.MazeGrid;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class PathFinder {

    public static class SearchResult {
        public String algorithmName;
        public List<Cell> path;
        public List<Cell> visitedOrder;
        public int totalCost;
        public long durationMicros;

        public SearchResult(String algorithmName, List<Cell> path, List<Cell> visitedOrder,
                            int totalCost, long durationMicros) {
            this.algorithmName = algorithmName;
            this.path = path;
            this.visitedOrder = visitedOrder;
            this.totalCost = totalCost;
            this.durationMicros = durationMicros;
        }
    }

    private static final int[][] DIRS = {{-1, 0}, {1, 0}, {0, -1}, {0, 1}};

    // 1. BFS (Queue kullanır - En az adım sayısını garanti eder)
    public static SearchResult solveBFS(MazeGrid maze) {
        long startTime = System.nanoTime();
        int R = maze.rows, C = maze.cols;
        boolean[][] visited = new boolean[R][C];
        Cell[][] parent = new Cell[R][C];
        List<Cell> visitedOrder = new ArrayList<>();

        CustomQueue<Cell> queue = new CustomQueue<>();
        Cell start = maze.getCell(maze.startRow, maze.startCol);
        queue.enqueue(start);
        visited[start.row][start.col] = true;

        boolean found = false;
        while (!queue.isEmpty()) {
            Cell curr = queue.dequeue();
            visitedOrder.add(curr);

            if (curr.row == maze.endRow && curr.col == maze.endCol) {
                found = true;
                break;
            }

            for (int[] d : DIRS) {
                int nr = curr.row + d[0], nc = curr.col + d[1];
                if (maze.isValid(nr, nc) && !visited[nr][nc] && maze.getCell(nr, nc).isWalkable()) {
                    visited[nr][nc] = true;
                    parent[nr][nc] = curr;
                    queue.enqueue(maze.getCell(nr, nc));
                }
            }
        }

        List<Cell> path = found ? reconstructPath(parent, maze) : new ArrayList<>();
        long micros = (System.nanoTime() - startTime) / 1000;
        return new SearchResult("BFS", path, visitedOrder, calculatePathCost(path), Math.max(micros, 1));
    }

    // 2. DFS (Stack kullanır - Derinlik öncelikli keşif)
    public static SearchResult solveDFS(MazeGrid maze) {
        long startTime = System.nanoTime();
        int R = maze.rows, C = maze.cols;
        boolean[][] visited = new boolean[R][C];
        Cell[][] parent = new Cell[R][C];
        List<Cell> visitedOrder = new ArrayList<>();

        CustomStack<Cell> stack = new CustomStack<>();
        Cell start = maze.getCell(maze.startRow, maze.startCol);
        stack.push(start);

        boolean found = false;
        while (!stack.isEmpty()) {
            Cell curr = stack.pop();
            if (visited[curr.row][curr.col]) continue;
            visited[curr.row][curr.col] = true;
            visitedOrder.add(curr);

            if (curr.row == maze.endRow && curr.col == maze.endCol) {
                found = true;
                break;
            }

            for (int[] d : DIRS) {
                int nr = curr.row + d[0], nc = curr.col + d[1];
                if (maze.isValid(nr, nc) && !visited[nr][nc] && maze.getCell(nr, nc).isWalkable()) {
                    parent[nr][nc] = curr;
                    stack.push(maze.getCell(nr, nc));
                }
            }
        }

        List<Cell> path = found ? reconstructPath(parent, maze) : new ArrayList<>();
        long micros = (System.nanoTime() - startTime) / 1000;
        return new SearchResult("DFS", path, visitedOrder, calculatePathCost(path), Math.max(micros, 1));
    }

    // 3. Dijkstra (MinHeap kullanır - En düşük zemin maliyetli yolu bulur)
    public static SearchResult solveDijkstra(MazeGrid maze) {
        long startTime = System.nanoTime();
        int R = maze.rows, C = maze.cols;
        int[][] dist = new int[R][C];
        for (int r = 0; r < R; r++)
            for (int c = 0; c < C; c++) dist[r][c] = Integer.MAX_VALUE;

        Cell[][] parent = new Cell[R][C];
        List<Cell> visitedOrder = new ArrayList<>();
        MinHeap<Cell> pq = new MinHeap<>(R * C);

        Cell start = maze.getCell(maze.startRow, maze.startCol);
        dist[start.row][start.col] = 0;
        pq.insert(start, 0);

        boolean found = false;
        while (!pq.isEmpty()) {
            Cell curr = pq.extractMin();
            visitedOrder.add(curr);

            if (curr.row == maze.endRow && curr.col == maze.endCol) {
                found = true;
                break;
            }

            for (int[] d : DIRS) {
                int nr = curr.row + d[0], nc = curr.col + d[1];
                if (maze.isValid(nr, nc) && maze.getCell(nr, nc).isWalkable()) {
                    Cell next = maze.getCell(nr, nc);
                    int newCost = dist[curr.row][curr.col] + next.getCost();
                    if (newCost < dist[nr][nc]) {
                        dist[nr][nc] = newCost;
                        parent[nr][nc] = curr;
                        pq.insert(next, newCost);
                    }
                }
            }
        }

        List<Cell> path = found ? reconstructPath(parent, maze) : new ArrayList<>();
        long micros = (System.nanoTime() - startTime) / 1000;
        return new SearchResult("DIJKSTRA", path, visitedOrder, calculatePathCost(path), Math.max(micros, 1));
    }

    // 4. A* Search (MinHeap + Manhattan Heuristic - En akıllı ve en hızlı en ucuz yol)
    public static SearchResult solveAStar(MazeGrid maze) {
        long startTime = System.nanoTime();
        int R = maze.rows, C = maze.cols;
        int[][] gScore = new int[R][C];
        for (int r = 0; r < R; r++)
            for (int c = 0; c < C; c++) gScore[r][c] = Integer.MAX_VALUE;

        Cell[][] parent = new Cell[R][C];
        List<Cell> visitedOrder = new ArrayList<>();
        MinHeap<Cell> openSet = new MinHeap<>(R * C);

        Cell start = maze.getCell(maze.startRow, maze.startCol);
        gScore[start.row][start.col] = 0;
        openSet.insert(start, heuristic(start.row, start.col, maze.endRow, maze.endCol));

        boolean found = false;
        while (!openSet.isEmpty()) {
            Cell curr = openSet.extractMin();
            visitedOrder.add(curr);

            if (curr.row == maze.endRow && curr.col == maze.endCol) {
                found = true;
                break;
            }

            for (int[] d : DIRS) {
                int nr = curr.row + d[0], nc = curr.col + d[1];
                if (maze.isValid(nr, nc) && maze.getCell(nr, nc).isWalkable()) {
                    Cell next = maze.getCell(nr, nc);
                    int tentativeG = gScore[curr.row][curr.col] + next.getCost();
                    if (tentativeG < gScore[nr][nc]) {
                        gScore[nr][nc] = tentativeG;
                        parent[nr][nc] = curr;
                        int fScore = tentativeG + heuristic(nr, nc, maze.endRow, maze.endCol);
                        openSet.insert(next, fScore);
                    }
                }
            }
        }

        List<Cell> path = found ? reconstructPath(parent, maze) : new ArrayList<>();
        long micros = (System.nanoTime() - startTime) / 1000;
        return new SearchResult("A_STAR", path, visitedOrder, calculatePathCost(path), Math.max(micros, 1));
    }

    private static int heuristic(int r1, int c1, int r2, int c2) {
        return Math.abs(r1 - r2) + Math.abs(c1 - c2);
    }

    private static List<Cell> reconstructPath(Cell[][] parent, MazeGrid maze) {
        List<Cell> path = new ArrayList<>();
        Cell curr = maze.getCell(maze.endRow, maze.endCol);
        while (curr != null) {
            path.add(curr);
            if (curr.row == maze.startRow && curr.col == maze.startCol) break;
            curr = parent[curr.row][curr.col];
        }
        Collections.reverse(path);
        return path;
    }

    private static int calculatePathCost(List<Cell> path) {
        if (path.isEmpty()) return 0;
        int sum = 0;
        for (int i = 1; i < path.size(); i++) {
            sum += path.get(i).getCost();
        }
        return sum;
    }
}
