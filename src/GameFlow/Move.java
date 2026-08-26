package GameFlow;

import Utils.Colors;
import Utils.Piece;
import Utils.Position;

public class Move {
    private Colors color;
    private Position from;
    private Position to;
    private Piece capturedPiece;

    public Move(Colors color, Position from, Position to, Piece capturedPiece) {
        this.color = color;
        this.from = from;
        this.to = to;
        this.capturedPiece = capturedPiece;
    }

    public Colors getColor() {
        return color;
    }

    public Piece getCapturedPiece() {
        return capturedPiece;
    }

    public Position getTo() {
        return to;
    }

    public Position getFrom() {
        return from;
    }

    public String toString() {
        return "" + getColor()  + " " + getFrom() + " -> " + getTo();
    }

    @Override
    public boolean equals(Object obj) {
        Move comp = (Move)obj;
        return color.equals(comp.color) && from.equals(comp.from) && to.equals(comp.to);
    }
}
