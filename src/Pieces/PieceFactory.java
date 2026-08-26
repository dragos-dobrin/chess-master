package Pieces;

import MoveStrategy.*;
import Utils.Colors;
import Utils.Piece;
import Utils.Position;

public class PieceFactory {
    public static Piece factory(Colors color, Position position, char pieceType) {
        switch (pieceType) {
            case 'P' -> {return new Pawn(color, position, new PawnMoveStrategy());}
            case 'B' -> {return new Bishop(color, position, new BishopMoveStrategy());}
            case 'N' -> {return new Knight(color, position, new KnightMoveStrategy());}
            case 'R' -> {return new Rook(color, position, new RookMoveStrategy());}
            case 'Q' -> {return new Queen(color, position, new QueenMoveStrategy());}
            case 'K' -> {return new King(color, position, new KingMoveStrategy());}
            default -> {
                System.out.println("Piesa nu este valida");
                return null;
            }
        }
    }
}
