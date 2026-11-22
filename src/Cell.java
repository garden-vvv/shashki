public class Cell {
    private int row;
    private int col;

    public Cell(int row, int col) {
        this.row = row;
        this.col = col;
    }

    public int getRow() {
        return row;
    }

    public int getCol() {
        return col;
    }

    // equals/hashCode нужны, чтобы сравнивать клетки в коллекциях
    @Override
    public boolean equals(Object o) {
        if (!(o instanceof Cell)) return false;
        Cell other = (Cell) o;
        return row == other.row && col == other.col;
    }

    @Override
    public int hashCode() {
        return row * 100 + col;
    }

    @Override
    public String toString() {
        return "(" + row + "," + col + ")";
    }
}
