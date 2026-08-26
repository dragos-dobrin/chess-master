package MoveStrategy;

import GameFlow.Board;
import Utils.Colors;
import Utils.Piece;
import Utils.Position;

import java.util.ArrayList;
import java.util.List;

public class BishopMoveStrategy implements MoveStrategy {
    public List<Position> getPossibleMoves(Board board, Position from) {
        List<Position> bishopMoves = new ArrayList<>();
        Position bishopPos = from;
        Colors color = board.getPieceAt(bishopPos).getColor();

        int[][] bishopDirections = {
                {1, 1},   // Dreapta-Sus
                {1, -1},  // Dreapta-Jos
                {-1, 1},  // Stanga-Sus
                {-1, -1}  // Stanga-Jos
        };

        for (int[] direction : bishopDirections) {
            int dx = direction[0];
            int dy = direction[1];

            for (int steps = 1; ; steps++) {
                Position potentialPos = new Position((char) (bishopPos.x + dx * steps), bishopPos.y + dy * steps);

                if (!board.isValid(potentialPos)) {
                    break;
                }

                Piece potentialMove = board.getPieceAt(potentialPos);

                if (potentialMove == null) {
                    bishopMoves.add(potentialPos);
                } else {
                    if (potentialMove.getColor() != color) {
                        bishopMoves.add(potentialPos);
                    }
                    break;
                }
            }
        }
        return bishopMoves;
    }
}
