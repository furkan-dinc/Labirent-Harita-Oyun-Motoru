package model;

public class MoveAction {
    public int row;
    public int col;
    public int previousType;
    public int newType;

    public MoveAction(int row, int col, int previousType, int newType) {
        this.row = row;
        this.col = col;
        this.previousType = previousType;
        this.newType = newType;
    }
}
