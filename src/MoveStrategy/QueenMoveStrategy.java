package MoveStrategy;

import GameFlow.Board;
import Utils.Position;

import java.util.ArrayList;
import java.util.List;

public class QueenMoveStrategy implements MoveStrategy{
    public List<Position> getPossibleMoves(Board board, Position from) {
        RookMoveStrategy rookStrategy = new RookMoveStrategy();
        BishopMoveStrategy bishopStrategy = new BishopMoveStrategy();

        List<Position> rookLikeMoves = rookStrategy.getPossibleMoves(board, from);
        List<Position> bishopLikeMoves = bishopStrategy.getPossibleMoves(board, from);

        List<Position> queenMoves = new ArrayList<>();
        queenMoves.addAll(rookLikeMoves);
        queenMoves.addAll(bishopLikeMoves);

        return queenMoves;

    }
}
