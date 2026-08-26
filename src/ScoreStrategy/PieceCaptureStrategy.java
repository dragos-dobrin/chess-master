package ScoreStrategy;

import Utils.Piece;

public class PieceCaptureStrategy implements ScoreStrategy{
    public int calculatePoints(Object piece) {
        if (!(piece instanceof Piece)) return 0;
        char pieceType = ((Piece) piece).type();
        return switch (pieceType) {
            case 'P' -> 10;
            case 'N', 'B' -> 30;
            case 'R' -> 50;
            case 'Q' -> 90;
            default -> 0;
        };
    }
}
