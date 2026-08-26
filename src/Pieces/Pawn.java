package Pieces;

import GameFlow.Board;
import MoveStrategy.MoveStrategy;
import Utils.Colors;
import Utils.Piece;
import Utils.Position;

import java.util.ArrayList;
import java.util.List;

public class Pawn extends Piece {
    char pieceType;

    public Pawn(Colors color, Position position) {
        super(color, position);
        pieceType = 'P';
    }

    public Pawn(Colors color, Position position, MoveStrategy moveStrategy) {
        super(color, position, moveStrategy);
        pieceType = 'P';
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
        return new Pawn(getColor(), getPosition(), getMoveStrategy());
    }
}
