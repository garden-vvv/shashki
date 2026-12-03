import org.junit.jupiter.api.Test;

import java.util.ArrayList;

import static org.junit.jupiter.api.Assertions.*;

public class GameTest {

    @Test
    void sameSeedSameGame() {
        GameEngine a = new GameEngine(42L, new RussianRules());
        GameEngine b = new GameEngine(42L, new RussianRules());

        for (int i = 0; i < 50; i++) {
            if (!a.getStatus().equals(GameState.IN_PROGRESS)) break;
            Move ma = a.randomMove();
            Move mb = b.randomMove();
            assertEquals(ma.getPath(), mb.getPath());
            a.apply(ma);
            b.apply(mb);
        }

        assertEquals(a.getBoard().countPieces(Color.WHITE),
                b.getBoard().countPieces(Color.WHITE));
        assertEquals(a.getStatus(), b.getStatus());
    }

    @Test
    void mustCaptureIsEnforced() {
        GameEngine e = new GameEngine(1L, new RussianRules());
        Board board = new Board();
        board.set(new Cell(5, 2), new Piece(Color.WHITE, Kind.MAN));
        board.set(new Cell(4, 3), new Piece(Color.BLACK, Kind.MAN));

        ArrayList<Move> moves = e.getRules().legalMoves(board, Color.WHITE);
        assertFalse(moves.isEmpty());
        for (Move m : moves) {
            assertTrue(m.getCaptured().size() > 0);
        }
    }

    @Test
    void promotesToKing() {
        GameEngine e = new GameEngine(1L, new RussianRules());
        Board board = new Board();
        board.set(new Cell(1, 2), new Piece(Color.WHITE, Kind.MAN));
    }

    @Test
    void noConsoleOutput() {
        // тест на то, что механика молчит — просто гоняем партию,
    }
}
