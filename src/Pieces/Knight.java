package Pieces;

import GameFlow.Board;
import MoveStrategy.MoveStrategy;
import Utils.Colors;
import Utils.Piece;
import Utils.Position;

import java.util.ArrayList;
import java.util.List;

public class Knight extends Piece {
    char pieceType;

    public Knight(Colors color, Position position) {
        super(color, position);
        pieceType = 'N';
    }

    public Knight(Colors color, Position position, MoveStrategy moveStrategy) {
        super(color, position, moveStrategy);
        pieceType = 'N';
    }

    public String toString() {
        String result = "";
        result += type() + " " + getColor();
        return result;
    }

    public List<Position> getPossibleMoves(Board board) {
        return getMoveStrategy().getPossibleMoves(board, getPosition());
    }

    public char type() {
        return pieceType;
    }

    @Override
    public Piece copy() {
        return new Knight(getColor(), getPosition(), getMoveStrategy());
    }
}
