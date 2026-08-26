package Pieces;

import GameFlow.Board;
import MoveStrategy.MoveStrategy;
import Utils.Colors;
import Utils.Piece;
import Utils.Position;

import java.util.ArrayList;
import java.util.List;

public class King extends Piece {
    char pieceType;

    public King(Colors color, Position position) {
        super(color, position);
        pieceType = 'K';
    }

    public King(Colors color, Position position, MoveStrategy moveStrategy) {
        super(color, position, moveStrategy);
        pieceType = 'K';
    }

    public String toString() {
        String result = "";
        result += type() + " " + getColor();
        return result;
    }

    public List<Position> getPossibleMoves(Board board) {
        return getMoveStrategy().getPossibleMoves(board, getPosition());
    }

    public boolean checkForCheck(Board board, Position kingPosition) {
        // nu poti sa dai check cu regele
        return false;
    }

    public char type() {
        return pieceType;
    }

    @Override
    public Piece copy() {
        return new King(getColor(), getPosition(), getMoveStrategy());
    }
}
