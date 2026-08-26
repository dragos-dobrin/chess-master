package MoveStrategy;

import GameFlow.Board;
import Utils.Colors;
import Utils.Piece;
import Utils.Position;

import java.util.ArrayList;
import java.util.List;

public class KingMoveStrategy implements MoveStrategy {
    @Override
    public List<Position> getPossibleMoves(Board board, Position from) {
        List<Position> kingMoves = new ArrayList<>();
        Position kingPos = from;
        Colors color = board.getPieceAt(kingPos).getColor();

        int[][] kingDirections = {
                {0, 1}, {0, -1}, {1, 0}, {-1, 0},   // Sus, Jos, Dreapta, Stanga
                {1, 1}, {-1, 1}, {1, -1}, {-1, -1}  // Diagonale
        };

        for (int[] direction : kingDirections) {
            int dx = direction[0];
            int dy = direction[1];

            Position potentialPos = new Position((char) (kingPos.x + dx), kingPos.y + dy);

            if (board.isValid(potentialPos)) {
                Piece potentialMove = board.getPieceAt(potentialPos);

                if (potentialMove == null || potentialMove.getColor() != color) {
                    kingMoves.add(potentialPos);
                }
            }
        }
        return kingMoves;
    }
}