package MoveStrategy;

import GameFlow.Board;
import Utils.Colors;
import Utils.Piece;
import Utils.Position;

import java.util.ArrayList;
import java.util.List;


public class RookMoveStrategy implements MoveStrategy {
    public List<Position> getPossibleMoves(Board board, Position from) {
        List<Position> rookMoves = new ArrayList<>();
        Position rookPos = from;
        Colors color = board.getPieceAt(rookPos).getColor();

        int[][] rookDirections = {
                {0, 1},  // Sus
                {0, -1}, // Jos
                {-1, 0}, // Stanga
                {1, 0}   // Dreapta
        };

        for (int[] direction : rookDirections) {
            int dx = direction[0];
            int dy = direction[1];

            for (int steps = 1; ; steps++) {
                Position potentialPos = new Position((char)(rookPos.x + dx * steps), rookPos.y + dy * steps);

                if (!board.isValid(potentialPos)) {
                    break;
                }
                Piece potentialMove = board.getPieceAt(potentialPos);

                if (potentialMove == null) {
                    rookMoves.add(potentialPos);
                } else {
                    if (potentialMove.getColor() != color) {
                        rookMoves.add(potentialPos);
                    }
                    break;
                }
            }
        }
        return rookMoves;
    }
}
