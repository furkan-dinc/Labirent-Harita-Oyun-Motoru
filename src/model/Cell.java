package model;

public class Cell {
    public static final int PATH = 0;
    public static final int WALL = 1;
    public static final int SWAMP = 2;

    public int row;
    public int col;
    public int type;

    public Cell(int row, int col, int type) {
        this.row = row;
        this.col = col;
        this.type = type;
    }

    public boolean isWalkable() {
        return type != WALL;
    }

    public int getCost() {
        if (type == SWAMP) return 5;
        return 1;
    }
}
