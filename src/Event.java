public class Event {
    public static final String MOVED = "Moved";
    public static final String CAPTURED = "Captured";
    public static final String PROMOTED = "Promoted";
    public static final String TURN_CHANGED = "TurnChanged";
    public static final String GAME_OVER = "GameOver";

    private String type;
    private String info;

    public Event(String type, String info) {
        this.type = type;
        this.info = info;
    }

    public String getType() {
        return type;
    }

    public String getInfo() {
        return info;
    }

    @Override
    public String toString() {
        return type + ": " + info;
    }
}
