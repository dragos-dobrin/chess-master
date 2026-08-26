package GameFlow;

import Pieces.*;
import ScoreStrategy.*;
import Utils.Colors;
import Utils.Piece;
import Utils.Position;

import javax.swing.*;
import java.util.ArrayList;
import java.util.List;
import java.util.TreeSet;

public class Player {
    String name;
    Colors color;
    private List<Piece> capturedPieces;
    private TreeSet<ChessPair<Position, Piece>> activePieces;
    private int gameScore;
    private ScoreStrategy captureStrategy = new PieceCaptureStrategy();

    public Player(String name, Colors color) {
        this.name = name;
        this.color = color;
        capturedPieces = new ArrayList<>();
        activePieces = new TreeSet<ChessPair<Position, Piece>>();
        gameScore = 0;
    }

    public void setPiecesOnTable(Board board) {
        for (ChessPair<Position, Piece> dummy : board.piecesOnBoard) {
            Piece toBeAdded = dummy.getValue();
            if (toBeAdded.getColor() == color)
                activePieces.add(new ChessPair<>(dummy.getKey(), dummy.getValue()));
        }
    }

    public Piece makeMove(Position from, Position to, Board board) {
        Piece newCapturedPiece = board.getPieceAt(to);
        Piece movingPiece = board.getPieceAt(from);

        // se face mutarea pe tabla
        board.movePiece(from, to);
        if(newCapturedPiece != null) {
            capturedPieces.add(newCapturedPiece);
            setPoints(captureStrategy.calculatePoints(newCapturedPiece));
        }
        removePair(from, movingPiece);
        addNewPair(to, movingPiece);

        return newCapturedPiece;
    }

    public List<Piece> getCapturedPieces() {
        return capturedPieces;
    }

    public List<ChessPair<Position, Piece>> getOwnedPieces() {
        return new ArrayList<>(activePieces);
    }

    public int getPoints() {
        return gameScore;
    }

    public void setPoints(int points) {
        gameScore += points;
    }

    public void removePair(Position pos, Piece piece) {
        ChessPair<Position, Piece> removedPair = new ChessPair<>(pos, piece);
        activePieces.remove(removedPair);
    }

    public void addNewPair(Position pos, Piece piece) {
        ChessPair<Position, Piece> addedPair = new ChessPair<>(pos, piece);
        activePieces.add(addedPair);
    }

    public Colors getColor() {
        return color;
    }

    public String toString () {
        return name;
    }
}
