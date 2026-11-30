import java.util.ArrayList;
import java.util.HashSet;

public class RussianRules implements RuleSet {

    @Override
    public int drawAfterHalfMoves() {
        return 30;
    }

    @Override
    public ArrayList<Move> legalMoves(Board board, Color color) {

        // 1. собираем все цепочки взятий для каждой фигуры
        ArrayList<Move> captures = new ArrayList<>();
        for (Cell from : board.cellsOf(color)) {
            captures.addAll(captureChains(board, from));
        }

        // обязательное взятие: если есть взятия — оставляем только самые длинные
        if (!captures.isEmpty()) {
            int max = 0;
            for (Move m : captures) {
                if (m.getCaptured().size() > max) {
                    max = m.getCaptured().size();
                }
            }
            ArrayList<Move> best = new ArrayList<>();
            for (Move m : captures) {
                if (m.getCaptured().size() == max) {
                    best.add(m);
                }
            }
            return best;
        }

        // 2. иначе — обычные ходы
        return simpleMoves(board, color);
    }

    // обычные ходы без взятия
    public ArrayList<Move> simpleMoves(Board board, Color color) {
        ArrayList<Move> result = new ArrayList<>();
        for (Cell from : board.cellsOf(color)) {
            Piece p = board.get(from);
            int[][] dirs;
            if (p.isKing()) {
                dirs = new int[][]{{1, 1}, {1, -1}, {-1, 1}, {-1, -1}};
            } else if (color == Color.WHITE) {
                dirs = new int[][]{{-1, -1}, {-1, 1}};
            } else {
                dirs = new int[][]{{1, -1}, {1, 1}};
            }

            for (int[] d : dirs) {
                int r = from.getRow() + d[0];
                int c = from.getCol() + d[1];

                while (true) {
                    if (r < 0 || r >= Board.SIZE || c < 0 || c >= Board.SIZE) break;
                    Cell to = new Cell(r, c);
                    if (board.get(to) != null) break;

                    ArrayList<Cell> path = new ArrayList<>();
                    path.add(from);
                    path.add(to);
                    result.add(new Move(path, new ArrayList<Cell>()));

                    if (!p.isKing()) break; // простая ходит только на 1
                    r += d[0];
                    c += d[1];
                }
            }
        }
        return result;
    }

    // рекурсивный поиск всех цепочек взятий из стартовой клетки
    public ArrayList<Move> captureChains(Board board, Cell start) {
        ArrayList<Move> result = new ArrayList<>();
        Piece piece = board.get(start);
        if (piece == null) return result;

        explore(board, start, start, piece,
                new ArrayList<Cell>(), new ArrayList<Cell>(),
                new HashSet<Cell>(), result);
        return result;
    }

    // рекурсивный обход: пробуем каждое направление, откатываем доску назад
    private void explore(Board board, Cell origin, Cell cur, Piece piece,
                         ArrayList<Cell> path, ArrayList<Cell> captured,
                         HashSet<Cell> visited, ArrayList<Move> result) {

        boolean extended = false;
        int[][] dirs = {{1, 1}, {1, -1}, {-1, 1}, {-1, -1}};

        for (int[] d : dirs) {
            Cell victim = null;
            ArrayList<Cell> lands = new ArrayList<>();

            if (piece.isKing()) {
                // дамка: ищем первую фигуру на диагонали
                int r = cur.getRow() + d[0];
                int c = cur.getCol() + d[1];
                while (true) {
                    if (r < 0 || r >= Board.SIZE || c < 0 || c >= Board.SIZE) break;
                    Cell probe = new Cell(r, c);
                    if (board.get(probe) != null) {
                        victim = probe;
                        break;
                    }
                    r += d[0];
                    c += d[1];
                }
                if (victim == null) continue;
                if (board.get(victim).getColor() == piece.getColor()) continue;
                if (visited.contains(victim)) continue;

                // приземлиться можно на любую свободную клетку за жертвой
                int rr = victim.getRow() + d[0];
                int cc = victim.getCol() + d[1];
                while (true) {
                    if (rr < 0 || rr >= Board.SIZE || cc < 0 || cc >= Board.SIZE) break;
                    Cell land = new Cell(rr, cc);
                    if (board.get(land) != null) break;
                    lands.add(land);
                    rr += d[0];
                    cc += d[1];
                }
            } else {
                // простая бьёт через соседа
                int vr = cur.getRow() + d[0];
                int vc = cur.getCol() + d[1];
                int lr = cur.getRow() + 2 * d[0];
                int lc = cur.getCol() + 2 * d[1];

                if (vr < 0 || vr >= Board.SIZE || vc < 0 || vc >= Board.SIZE) continue;
                if (lr < 0 || lr >= Board.SIZE || lc < 0 || lc >= Board.SIZE) continue;

                Cell v = new Cell(vr, vc);
                Cell l = new Cell(lr, lc);

                if (board.get(v) == null) continue;
                if (board.get(v).getColor() == piece.getColor()) continue;
                if (board.get(l) != null) continue;
                if (visited.contains(v)) continue;

                victim = v;
                lands.add(l);
            }

            for (Cell land : lands) {
                // применяем ход на доске
                Piece savedVictim = board.get(victim);
                board.clear(cur);
                board.clear(victim);
                board.set(land, piece);

                path.add(land);
                captured.add(victim);
                visited.add(victim);

                explore(board, origin, land, piece, path, captured, visited, result);
                extended = true;

                // откат
                visited.remove(victim);
                captured.remove(captured.size() - 1);
                path.remove(path.size() - 1);
                board.clear(land);           // ← ИСПРАВЛЕНИЕ: очищаем клетку приземления
                board.set(cur, piece);
                board.set(victim, savedVictim);
            }
        }

        // тупик, и что-то съели — цепочка готова
        if (!extended && !captured.isEmpty()) {
            ArrayList<Cell> fullPath = new ArrayList<>();
            fullPath.add(origin);
            fullPath.addAll(path);
            result.add(new Move(fullPath, new ArrayList<Cell>(captured)));
        }
    }
}