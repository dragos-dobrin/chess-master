package GameFlow;

import Pieces.*;
import Utils.Colors;
import Utils.InvalidMoveException;
import Utils.Piece;
import Utils.Position;

import javax.swing.*;
import java.util.List;
import java.util.Scanner;
import java.util.TreeSet;

import static Utils.Colors.BLACK;
import static Utils.Colors.WHITE;

public class Board {
    public TreeSet<ChessPair<Position, Piece>> piecesOnBoard;

    public Board() {
        piecesOnBoard = new TreeSet<>();
    }

    public Board(TreeSet<ChessPair<Position, Piece>> piecesOnBoard) {
        this.piecesOnBoard = piecesOnBoard;
    }

    public void initialize() {
        int whiteBackLine = 1;
        int whiteFrontLine = 2;
        int blackBackLine = 8;
        int blackFrontLine = 7;
        piecesOnBoard.add(new ChessPair<>(new Position('A', whiteBackLine),
                PieceFactory.factory(WHITE, new Position('A', whiteBackLine), 'R')));
        piecesOnBoard.add(new ChessPair<>(new Position('B', whiteBackLine),
                PieceFactory.factory(WHITE, new Position('B', whiteBackLine), 'N')));
        piecesOnBoard.add(new ChessPair<>(new Position('C', whiteBackLine),
                PieceFactory.factory(WHITE, new Position('C', whiteBackLine), 'B')));
        piecesOnBoard.add(new ChessPair<>(new Position('D', whiteBackLine),
                PieceFactory.factory(WHITE, new Position('D', whiteBackLine), 'Q')));
        piecesOnBoard.add(new ChessPair<>(new Position('E', whiteBackLine),
                PieceFactory.factory(WHITE, new Position('E', whiteBackLine), 'K')));
        piecesOnBoard.add(new ChessPair<>(new Position('F', whiteBackLine),
                PieceFactory.factory(WHITE, new Position('F', whiteBackLine), 'B')));
        piecesOnBoard.add(new ChessPair<>(new Position('G', whiteBackLine),
                PieceFactory.factory(WHITE, new Position('G', whiteBackLine), 'N')));
        piecesOnBoard.add(new ChessPair<>(new Position('H', whiteBackLine),
                PieceFactory.factory(WHITE, new Position('H', whiteBackLine), 'R')));

        for (int i = 0; i < 8; i++) {
            Position pawnWhitePos = new Position((char)('A' + i), whiteFrontLine);
            piecesOnBoard.add(new ChessPair<> (pawnWhitePos, PieceFactory.factory(WHITE, pawnWhitePos, 'P')));
        }


        piecesOnBoard.add(new ChessPair<>(new Position('A', blackBackLine),
                PieceFactory.factory(BLACK, new Position('A', blackBackLine), 'R')));
        piecesOnBoard.add(new ChessPair<>(new Position('B', blackBackLine),
                PieceFactory.factory(BLACK, new Position('B', blackBackLine), 'N')));
        piecesOnBoard.add(new ChessPair<>(new Position('C', blackBackLine),
                PieceFactory.factory(BLACK, new Position('C', blackBackLine), 'B')));
        piecesOnBoard.add(new ChessPair<>(new Position('D', blackBackLine),
                PieceFactory.factory(BLACK, new Position('D', blackBackLine), 'Q')));
        piecesOnBoard.add(new ChessPair<>(new Position('E', blackBackLine),
                PieceFactory.factory(BLACK, new Position('E', blackBackLine), 'K')));
        piecesOnBoard.add(new ChessPair<>(new Position('F', blackBackLine),
                PieceFactory.factory(BLACK, new Position('F', blackBackLine), 'B')));
        piecesOnBoard.add(new ChessPair<>(new Position('G', blackBackLine),
                PieceFactory.factory(BLACK, new Position('G', blackBackLine), 'N')));
        piecesOnBoard.add(new ChessPair<>(new Position('H', blackBackLine),
                PieceFactory.factory(BLACK, new Position('H', blackBackLine), 'R')));

        for (int i = 0; i < 8; i++) {
            Position pawnBlackPos = new Position((char) ('A' + i), blackFrontLine);
            piecesOnBoard.add(new ChessPair<>(pawnBlackPos, PieceFactory.factory(BLACK, pawnBlackPos, 'P')));
        }

    }

    public void movePiece(Position from, Position to) throws InvalidMoveException {
        if (isValidMove(from, to)) {
            Piece removedPiece = getPieceAt(to);
            // scot piesa de la pozitia to
            if (removedPiece != null) {
                ChessPair<Position, Piece> dummy = new ChessPair<>(removedPiece.getPosition(), removedPiece);
                piecesOnBoard.remove(dummy);
            }
            // update la pozitia to cu piesa care se afla la from
            Piece movedPiece = getPieceAt(from);
            ChessPair<Position, Piece> currentPiece = new ChessPair<>(from, null);
            piecesOnBoard.remove(currentPiece);

            movedPiece.setPosition(to);
            ChessPair<Position, Piece> updatedPair = new ChessPair<>(to, movedPiece);
            piecesOnBoard.add(updatedPair);
        } else {
            throw new InvalidMoveException("Move is not valid!");
        }
    }

    public Position getKingPos(Colors color) {
        for (ChessPair<Position, Piece> dummy : piecesOnBoard) {
            Piece potentialKing = dummy.getValue();
            if (potentialKing.getColor() == color && potentialKing instanceof King)
                return dummy.getKey();
        }
        return null;
    }

    public Piece getPieceAt(Position position) {
        ChessPair<Position, Piece> dummyPair = new ChessPair<>(position, null);

        for (ChessPair<Position, Piece> existingPair : piecesOnBoard) {
            if (existingPair.compareTo(dummyPair) == 0) {
                return existingPair.getValue();
            }
        }
        return null;
    }

    public boolean isValidMove(Position from, Position to) {
        Piece movingPiece = getPieceAt(from);
        if (movingPiece == null)
            return false;

        List<Position> potentialMoves = movingPiece.getPossibleMoves(this);
        if (!(potentialMoves.contains(to)))
            return false;
        Colors currentColor = movingPiece.getColor();
        // daca regele e in sah, nu se poate face mutarea
        if (isKingInCheck(from, to, currentColor))
            return false;

        return true;
    }

    public boolean isKingInCheck(Position from, Position to, Colors color) {
        TreeSet<ChessPair<Position, Piece>> simulation = new TreeSet<>(piecesOnBoard);
        Piece removedPiece = getPieceAt(to);
        // scot piesa de la pozitia to
        if (removedPiece != null) {
            ChessPair<Position, Piece> dummy = new ChessPair<>(removedPiece.getPosition(), removedPiece);
            simulation.remove(dummy);
        }
        // update la pozitia to cu piesa care se afla la from
        Piece movedPiece = getPieceAt(from).copy();
        ChessPair<Position, Piece> currentPiece = new ChessPair<>(from, null);
        simulation.remove(currentPiece);

        movedPiece.setPosition(to);
        ChessPair<Position, Piece> simulationPair = new ChessPair<>(to, movedPiece);
        simulation.add(simulationPair);

        // creez o tabla noua pt noul treeset ul simulat
        Board simulatedBoard = new Board(simulation);
        Position kingPos = simulatedBoard.getKingPos(color);
        for (ChessPair<Position, Piece> dummy : simulation) {
            Piece potentialThreat = dummy.getValue();
            // daca piesele adverse au in lista de posibile mutari pozitia regelui, inseamna ca este in sah
            if (potentialThreat.getColor() != color) {
                if (potentialThreat.checkForCheck(simulatedBoard, kingPos)) {
                    return true;
                }
            }
        }
        return false;
    }

    public boolean isKingAttacked(Colors color) {
        Position kingPos = getKingPos(color);
        for (ChessPair<Position, Piece> dummy : piecesOnBoard) {
            Piece potentialThreat = dummy.getValue();
            if (potentialThreat.getColor() != color) {
                if (potentialThreat.checkForCheck(this, kingPos)) {
                    return true;
                }
            }
        }
        return false;
    }

    public boolean isValid(Position position) {
        return position.x >= 'A' && position.x <= 'H' && position.y >= 1 && position.y <= 8;
    }

    public String toString() {
        return displayBoard(Colors.WHITE);
    }

    public void putPiece(Piece piece) {
        this.piecesOnBoard.add(new ChessPair<>(piece.getPosition(), piece));
    }

    public String displayBoard(Colors perspective) {
        int squareSize = 5;
        String[][] board = new String[8][8];
        String emptyContent = ". .";

        for (int i = 0; i < 8; i++) {
            for (int j = 0; j < 8; j++) {
                board[i][j] = centerString(squareSize, emptyContent);
            }
        }
        for (ChessPair<Position, Piece> pair : piecesOnBoard) {
            Position pos = pair.getKey();
            Piece piece = pair.getValue();

            int colIndex = pos.x - 'A';
            int rowIndex = 8 - pos.y;

            String symbol = String.valueOf(piece.type());
            String colorChar = piece.getColor().name().substring(0, 1);
            String pieceContent = symbol + "-" + colorChar;

            board[rowIndex][colIndex] = centerString(squareSize, pieceContent);
        }

        StringBuilder sb = new StringBuilder();
        String horizontalLine = "  " + "-".repeat(squareSize * 8 + 9) + "\n";
        sb.append(horizontalLine);
        boolean isWhite = (perspective == Colors.WHITE);

        for (int i = 0; i < 8; i++) {
            int row = isWhite ? i : (7 - i);

            sb.append(8 - row).append(" |");

            for (int j = 0; j < 8; j++) {
                int col = isWhite ? j : (7 - j);
                sb.append(board[row][col]).append("|");
            }
            sb.append(" ").append(8 - row).append("\n");
            sb.append(horizontalLine);
        }

        sb.append("   ");
        for (int j = 0; j < 8; j++) {
            int colIndex = isWhite ? j : (7 - j);

            char colLetter = (char) ('A' + colIndex);
            String letterStr = String.valueOf(colLetter);

            sb.append(centerString(squareSize, letterStr));
            sb.append(" ");
        }
        sb.append("\n");

        return sb.toString();
    }

    private String centerString(int width, String s) {
        if (s.length() >= width) {
            return s;
        }
        int padding = (width - s.length()) / 2;
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < padding; i++) {
            sb.append(" ");
        }
        sb.append(s);
        while (sb.length() < width) {
            sb.append(" ");
        }
        return sb.toString();
    }
}
