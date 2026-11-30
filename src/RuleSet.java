import java.util.ArrayList;

public interface RuleSet {

    ArrayList<Move> legalMoves(Board board, Color color);

    int drawAfterHalfMoves();
}
