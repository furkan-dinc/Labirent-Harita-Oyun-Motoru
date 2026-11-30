package model;

public class MazeGrid {
    public int mapId;
    public String mapName;
    public int rows;
    public int cols;
    public int startRow;
    public int startCol;
    public int endRow;
    public int endCol;
    public Cell[][] grid;

    public MazeGrid(int mapId, String mapName, int rows, int cols,
                    int startRow, int startCol, int endRow, int endCol) {
        this.mapId = mapId;
        this.mapName = mapName;
        this.rows = rows;
        this.cols = cols;
        this.startRow = startRow;
        this.startCol = startCol;
        this.endRow = endRow;
        this.endCol = endCol;
        this.grid = new Cell[rows][cols];
    }

    public boolean isValid(int r, int c) {
        return r >= 0 && r < rows && c >= 0 && c < cols;
    }

    public Cell getCell(int r, int c) {
        if (!isValid(r, c)) return null;
        return grid[r][c];
    }

    public void setCellType(int r, int c, int newType) {
        if (isValid(r, c)) {
            grid[r][c].type = newType;
        }
    }
}
