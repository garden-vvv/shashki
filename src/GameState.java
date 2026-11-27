public class GameState {

    public static final String IN_PROGRESS = "IN_PROGRESS";
    public static final String WHITE_WIN = "WHITE_WIN";
    public static final String BLACK_WIN = "BLACK_WIN";
    public static final String DRAW = "DRAW";

    private Board board;
    private Color turn;
    private int halfMovesWithoutCapture;
    private String status;

    public GameState(Board board, Color turn, int halfMovesWithoutCapture, String status) {
        this.board = board;
        this.turn = turn;
        this.halfMovesWithoutCapture = halfMovesWithoutCapture;
        this.status = status;
    }

    public Board getBoard() {
        return board;
    }

    public Color getTurn() {
        return turn;
    }

    public int getHalfMovesWithoutCapture() {
        return halfMovesWithoutCapture;
    }

    public String getStatus() {
        return status;
    }
}
