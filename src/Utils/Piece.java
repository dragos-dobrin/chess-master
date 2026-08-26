package Utils;

import GameFlow.Board;
import MoveStrategy.MoveStrategy;

import java.util.List;

public abstract class Piece implements ChessPiece {
    private Colors color;
    private Position position;
    private MoveStrategy moveStrategy;

    public Piece(Colors color, Position position) {
        this.color = color;
        this.position = position;
    }

    public Piece(Colors color, Position position, MoveStrategy moveStrategy) {
        this.color = color;
        this.position = position;
        this.moveStrategy = moveStrategy;

    }

    public MoveStrategy getMoveStrategy() {return moveStrategy;}

    public Colors getColor() {
        return color;
    }

    public Position getPosition() {
        return position;
    }

    public void setPosition(Position position) {
        this.position = position;
    }

    // same behavior for all pieces, so I kept it here
    public boolean checkForCheck(Board board, Position kingPosition) {
        List<Position> possiblePos = getPossibleMoves(board);
        for (Position dummyPos : possiblePos) {
            if (dummyPos.equals(kingPosition))
                return true;
        }
        return false;
    }

    // added this to help me check whether a position is on the board or not
    public boolean isValidPosition(Position toBeTested) {
        boolean cond1 = 'A' <= toBeTested.x && toBeTested.x <= 'H';
        boolean cond2 = 1 <= toBeTested.y && toBeTested.y <= 8;
        return cond1 && cond2;
    }
    public abstract char type();
    public abstract Piece copy();
}
