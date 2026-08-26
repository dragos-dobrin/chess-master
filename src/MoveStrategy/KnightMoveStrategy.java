package MoveStrategy;

import GameFlow.Board;
import Utils.Colors;
import Utils.Piece;
import Utils.Position;

import java.util.ArrayList;
import java.util.List;

public class KnightMoveStrategy implements MoveStrategy {
    public List<Position> getPossibleMoves(Board board, Position from) {
        List<Position> knightMoves = new ArrayList<>();
        Position knightPos = from;
        Colors color = board.getPieceAt(knightPos).getColor();
        int[][] knightDirections = {
                {-2, 1}, {2, 1}, {-1, 2}, {1, 2},
                {-2, -1}, {2, -1}, {-1, -2}, {1, -2}
        };

        for (int[] dummy : knightDirections){
            int dx = dummy[0];
            int dy = dummy[1];

            Position potentialPos = new Position((char)(knightPos.x + dx), knightPos.y + dy);
            if (board.isValid(potentialPos)) {
                Piece potentialMove = board.getPieceAt(potentialPos);
                if (potentialMove == null || color != potentialMove.getColor())
                    knightMoves.add(potentialPos);
            }
        }

        return knightMoves;
    }
}
