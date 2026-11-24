import java.util.ArrayList;
import java.util.Comparator;

public class Move {
    private ArrayList<Cell> path;
    private ArrayList<Cell> captured;

    public Move(ArrayList<Cell> path, ArrayList<Cell> captured) {
        this.path = path;
        this.captured = captured;
    }

    public ArrayList<Cell> getPath() {
        return path;
    }

    public ArrayList<Cell> getCaptured() {
        return captured;
    }

    public Cell getFrom() {
        return path.get(0);
    }

    public Cell getTo() {
        return path.get(path.size() - 1);
    }

    // компаратор: больше взятий — "больше" ход
    public static final Comparator<Move> BY_CAPTURES_DESC =
            Comparator.comparingInt((Move m) -> m.getCaptured().size()).reversed();
}
