public class Piece {
    private Color color;
    private Kind kind;

    public Piece(Color color, Kind kind) {
        this.color = color;
        this.kind = kind;
    }

    public Color getColor() {
        return color;
    }

    public Kind getKind() {
        return kind;
    }

    public boolean isKing() {
        return kind == Kind.KING;
    }

    public Piece makeKing() {
        return new Piece(color, Kind.KING);
    }
}
