import java.util.ArrayList;
import java.util.Random;

public class GameEngine {

    private Random rng;
    private RuleSet rules;
    private Board board;
    private Color turn;
    private int halfMovesWithoutCapture;
    private String status;

    public GameEngine(long seed, RuleSet rules) {
        this.rng = new Random(seed);
        this.rules = rules;
        reset();
    }

    public void reset() {
        this.board = Board.initial();
        this.turn = Color.WHITE;
        this.halfMovesWithoutCapture = 0;
        this.status = GameState.IN_PROGRESS;
    }

    public GameState state() {
        return new GameState(board.copy(), turn, halfMovesWithoutCapture, status);
    }

    public Random getRng() {
        return rng;
    }

    public ArrayList<Move> legalMoves() {
        if (!status.equals(GameState.IN_PROGRESS)) {
            return new ArrayList<Move>();
        }
        return rules.legalMoves(board, turn);
    }

    // применяем ход, возвращаем события. Ничего не печатаем.
    public ArrayList<Event> apply(Move move) {
        if (!status.equals(GameState.IN_PROGRESS)) {
            throw new IllegalStateException("Game over");
        }

        // проверка легальности
        boolean ok = false;
        for (Move m : legalMoves()) {
            if (samePath(m.getPath(), move.getPath())) {
                ok = true;
                break;
            }
        }
        if (!ok) {
            throw new IllegalArgumentException("Illegal move");
        }

        ArrayList<Event> events = new ArrayList<>();
        Color mover = turn;

        // перемещение
        Piece piece = board.get(move.getFrom());
        board.clear(move.getFrom());
        board.set(move.getTo(), piece);
        events.add(new Event(Event.MOVED,
                mover + " " + move.getFrom() + " -> " + move.getTo()));

        // взятия
        if (move.getCaptured().size() > 0) {
            for (Cell c : move.getCaptured()) {
                board.clear(c);
            }
            events.add(new Event(Event.CAPTURED,
                    mover + " took " + move.getCaptured().size()));
            halfMovesWithoutCapture = 0;
        } else {
            halfMovesWithoutCapture = halfMovesWithoutCapture + 1;
        }

        // превращение в дамку
        int lastRow = move.getTo().getRow();
        boolean promote = false;
        if (mover == Color.WHITE && lastRow == 0) promote = true;
        if (mover == Color.BLACK && lastRow == Board.SIZE - 1) promote = true;
        if (!piece.isKing() && promote) {
            board.set(move.getTo(), piece.makeKing());
            events.add(new Event(Event.PROMOTED, mover + " -> KING"));
        }

        // смена хода
        turn = turn.other();
        events.add(new Event(Event.TURN_CHANGED, turn.toString()));

        // условия завершения
        updateStatus();
        if (!status.equals(GameState.IN_PROGRESS)) {
            events.add(new Event(Event.GAME_OVER, status));
        }

        return events;
    }

    private void updateStatus() {
        ArrayList<Move> opponentMoves = rules.legalMoves(board, turn);
        if (opponentMoves.isEmpty()) {
            if (turn == Color.WHITE) {
                status = GameState.BLACK_WIN;
            } else {
                status = GameState.WHITE_WIN;
            }
            return;
        }
        if (halfMovesWithoutCapture >= rules.drawAfterHalfMoves()) {
            status = GameState.DRAW;
        }
    }

    // случайный ход — воспроизводимость благодаря seed
    public Move randomMove() {
        ArrayList<Move> moves = legalMoves();
        if (moves.isEmpty()) {
            throw new IllegalStateException(
                    "No moves: turn=" + turn
                            + " status=" + status
                            + " W=" + board.countPieces(Color.WHITE)
                            + " B=" + board.countPieces(Color.BLACK)
                            + " half=" + halfMovesWithoutCapture
            );
        }
        return moves.get(rng.nextInt(moves.size()));
    }

    private boolean samePath(ArrayList<Cell> a, ArrayList<Cell> b) {
        if (a.size() != b.size()) return false;
        for (int i = 0; i < a.size(); i++) {
            if (!a.get(i).equals(b.get(i))) {
                return false;
            }
        }
        return true;
    }

    // ---------------------------------------------------------------
    // Методы для тестов
    // ---------------------------------------------------------------
    public void setBoard(Board board) {
        this.board = board;
    }

    public void setTurn(Color turn) {
        this.turn = turn;
    }

    public Board getBoard() {
        return board;
    }

    public String getStatus() {
        return status;
    }
    public RuleSet getRules() {
        return rules;
    }
    public Color getTurn() {
        return turn;
    }

}
