public class Main {
    public static void main(String[] args) {
        GameEngine engine = new GameEngine(42L, new RussianRules());
        int step = 0;
        while (engine.getStatus().equals(GameState.IN_PROGRESS) && step < 300) {
            if (engine.legalMoves().isEmpty()) {
                break;
            }
            engine.apply(engine.randomMove());
            step++;
        }
    }
}