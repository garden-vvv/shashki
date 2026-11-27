import java.util.ArrayList;

public class Board {

    public static final int SIZE = 8;

    private Piece[][] grid;

    public Board() {
        this.grid = new Piece[SIZE][SIZE];
    }

    public Board copy() {
        Board b = new Board();
        for (int r = 0; r < SIZE; r++) {
            for (int c = 0; c < SIZE; c++) {
                b.grid[r][c] = this.grid[r][c];
            }
        }
        return b;
    }

    public static boolean isPlayable(int r, int c) {
        return (r + c) % 2 == 1;
    }

    public Piece get(Cell cell) {
        return grid[cell.getRow()][cell.getCol()];
    }

    public void set(Cell cell, Piece p) {
        grid[cell.getRow()][cell.getCol()] = p;
    }

    public void clear(Cell cell) {
        grid[cell.getRow()][cell.getCol()] = null;
    }

    public static Board initial() {
        Board b = new Board();
        for (int r = 0; r < 3; r++) {
            for (int c = 0; c < SIZE; c++) {
                if (isPlayable(r, c)) {
                    b.set(new Cell(r, c), new Piece(Color.BLACK, Kind.MAN));
                }
            }
        }
        for (int r = SIZE - 3; r < SIZE; r++) {
            for (int c = 0; c < SIZE; c++) {
                if (isPlayable(r, c)) {
                    b.set(new Cell(r, c), new Piece(Color.WHITE, Kind.MAN));
                }
            }
        }
        return b;
    }

    public ArrayList<Cell> cellsOf(Color color) {
        ArrayList<Cell> result = new ArrayList<>();
        for (int r = 0; r < SIZE; r++) {
            for (int c = 0; c < SIZE; c++) {
                Piece p = grid[r][c];
                if (p != null && p.getColor() == color) {
                    result.add(new Cell(r, c));
                }
            }
        }
        return result;
    }

    public int countPieces(Color color) {
        return cellsOf(color).size();
    }
}
