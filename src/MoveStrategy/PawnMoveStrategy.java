package MoveStrategy;

import GameFlow.Board;
import Utils.Colors;
import Utils.Piece;
import Utils.Position;

import java.util.ArrayList;
import java.util.List;

public class PawnMoveStrategy implements MoveStrategy{

    public List<Position> getPossibleMoves(Board board, Position from) {
        List<Position> pawnMoves = new ArrayList<>();
        Position pawnPos = from;
        Piece pawn = board.getPieceAt(pawnPos);
        Colors color = pawn.getColor();

        // pawn is white
        if (color == Colors.WHITE) {
            // one square
            Position incOne = new Position(pawnPos.x, pawnPos.y + 1);
            if (board.isValid(incOne)) {
                Piece block1 = board.getPieceAt(incOne);
                if (block1 == null) {
                    pawnMoves.add(incOne);

                    // two squares - doar dacă prima pătrățică e liberă
                    if (pawnPos.y == 2) {
                        Position incTwo = new Position(pawnPos.x, pawnPos.y + 2);
                        if (board.isValid(incTwo)) {
                            Piece block2 = board.getPieceAt(incTwo);
                            if (block2 == null) {
                                pawnMoves.add(incTwo);
                            }
                        }
                    }
                }
            }

            // check if it can take enemy pieces
            Position diagLeft = new Position((char) (pawnPos.x - 1), pawnPos.y + 1);
            Position diagRight = new Position((char) (pawnPos.x + 1), pawnPos.y + 1);

            if (board.isValid(diagLeft)) {
                Piece potentialTake1 = board.getPieceAt(diagLeft);
                if (potentialTake1 != null && potentialTake1.getColor() != color) {
                    pawnMoves.add(diagLeft);
                }
            }
            if (board.isValid(diagRight)) {
                Piece potentialTake2 = board.getPieceAt(diagRight);
                if (potentialTake2 != null && potentialTake2.getColor() != color) {
                    pawnMoves.add(diagRight);
                }
            }
        }

        // pawn is black
        if (color == Colors.BLACK) {
            // one square
            Position incOne = new Position(pawnPos.x, pawnPos.y - 1);
            if (board.isValid(incOne)) {
                Piece block1 = board.getPieceAt(incOne);
                if (block1 == null) {
                    pawnMoves.add(incOne);

                    // two squares
                    if (pawnPos.y == 7) {
                        Position incTwo = new Position(pawnPos.x, pawnPos.y - 2);
                        if (board.isValid(incTwo)) {
                            Piece block2 = board.getPieceAt(incTwo);
                            if (block2 == null) {
                                pawnMoves.add(incTwo);
                            }
                        }
                    }
                }
            }

            // check if it can take enemy pieces
            Position diagLeft = new Position((char) (pawnPos.x - 1), pawnPos.y - 1);
            Position diagRight = new Position((char) (pawnPos.x + 1), pawnPos.y - 1);

            if (board.isValid(diagLeft)) {
                Piece potentialTake1 = board.getPieceAt(diagLeft);
                if (potentialTake1 != null && potentialTake1.getColor() != color) {
                    pawnMoves.add(diagLeft);
                }
            }
            if (board.isValid(diagRight)) {
                Piece potentialTake2 = board.getPieceAt(diagRight);
                if (potentialTake2 != null && potentialTake2.getColor() != color) {
                    pawnMoves.add(diagRight);
                }
            }
        }

        return pawnMoves;
    }
}
