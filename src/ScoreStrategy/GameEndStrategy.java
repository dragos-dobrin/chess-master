package ScoreStrategy;

public class GameEndStrategy implements ScoreStrategy{
    public int calculatePoints(Object context) {
        return switch (context.toString()) {
            case "WIN" -> 300;
            case "DRAW" -> 150;
            case "RESIGN" -> -150;
            case "LOSS"-> -300;
            default -> 0;
        };
    }
}
