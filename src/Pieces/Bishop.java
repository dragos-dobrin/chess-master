package Pieces;

import GameFlow.Board;
import MoveStrategy.MoveStrategy;
import Utils.Colors;
import Utils.Piece;
import Utils.Position;

import java.util.ArrayList;
import java.util.List;

public class Bishop extends Piece {
    char pieceType;

    public Bishop(Colors color, Position position) {
        super(color, position);
        pieceType = 'B';
    }

    public Bishop(Colors color, Position position, MoveStrategy moveStrategy) {
        super(color, position, moveStrategy);
        pieceType = 'B';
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
        return new Bishop(getColor(), getPosition(), getMoveStrategy());
    }
}
