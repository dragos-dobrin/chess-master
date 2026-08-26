package GameFlow;

import ScoreStrategy.GameEndStrategy;
import Utils.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class Game {
    public int gameId;
    public Board gameBoard;
    public Player player;
    public Player computer;
    public ArrayList<Move> moveHistory;
    public int playerId;
    private List<GameObserver> observers = new ArrayList<>();
    private List<GameStatusObserver> statusObservers = new ArrayList();
    private GameEndStrategy gameEndStrategy = new GameEndStrategy();

    public void addStatusObserver(GameStatusObserver observer) {
        statusObservers.add(observer);
    }

    public void removeStatusObserver(GameStatusObserver observer) {
        statusObservers.remove(observer);
    }

    public void resign() {
        int points = gameEndStrategy.calculatePoints("RESIGN");
        points += player.getPoints();
        notifyEndGame(points, "RESIGNED");
    }

    public void checkGameState() {
        if (checkForCheckMate()) {
            String result = (moveHistory.getLast().getColor() == player.getColor()) ? "VICTORY!" : "LOSS";
            int points = gameEndStrategy.calculatePoints(result.contains("VICTORY") ? "WIN" : "LOSS");
            points += player.getPoints();
            notifyEndGame(points, result);
        } else if (draw()) {
            int points = gameEndStrategy.calculatePoints("DRAW");
            points += player.getPoints();
            notifyEndGame(points, "DRAW");
        }
    }

    public void notifyEndGame(int score, String message) {
        for (GameStatusObserver obs : statusObservers) {
            obs.onGameEnded(score, message);
        }
    }

    public void addObserver(GameObserver observer) {
        observers.add(observer);
    }

    public void removeObserver(GameObserver observer) {
        observers.remove(observer);
    }

    private void notifyMoveMade(Move move) {
        for (GameObserver obs : observers)
            obs.onMoveMade(move);
    }

    private void notifyPieceCaptured(Piece piece) {
        for (GameObserver obs : observers)
            obs.onPieceCaptured(piece);
    }

    public Game(int gameId, String playerName, Colors playerColor) {
        this.gameId = gameId;
        player = new Player(playerName, playerColor);
        Colors computerColor = (playerColor == Colors.WHITE) ? Colors.BLACK : Colors.WHITE;
        computer = new Player("Computer", computerColor);
        moveHistory = new ArrayList<>();
    }

    public void start() {
        gameBoard = new Board();
        gameBoard.initialize();
        player.setPiecesOnTable(gameBoard);
        computer.setPiecesOnTable(gameBoard);
    }

    public void resume() {
        System.out.println("Joc reluat cu succes!");
        player.setPiecesOnTable(gameBoard);
        computer.setPiecesOnTable(gameBoard);
    }

    public void switchPlayer() {
        playerId = (playerId + 1) % 2;
        Player current = (playerId == 0) ? player : computer;
        for (GameObserver obs : observers) obs.onPlayerSwitch(current);
    }

    public boolean checkForCheckMate() {
        boolean hasMoves = false;

        if (playerId == 0) {
            for (ChessPair<Position, Piece> dummy : player.getOwnedPieces()) {
                Piece currentPiece = dummy.getValue();
                Position currentPos = dummy.getKey();
                for (Position dummyPos : currentPiece.getPossibleMoves(gameBoard)) {
                    if (gameBoard.isValidMove(currentPos, dummyPos)) {
                        hasMoves = true; // Am găsit o mutare, nu e final de joc
                        break;
                    }
                }
                if (hasMoves) break;
            }

            return !hasMoves && gameBoard.isKingAttacked(player.getColor());

        } else {
            for (ChessPair<Position, Piece> dummy : computer.getOwnedPieces()) {
                Piece currentPiece = dummy.getValue();
                Position currentPos = dummy.getKey();
                for (Position dummyPos : currentPiece.getPossibleMoves(gameBoard)) {
                    if (gameBoard.isValidMove(currentPos, dummyPos)) {
                        hasMoves = true;
                        break;
                    }
                }
                if (hasMoves) break;
            }
            return !hasMoves && gameBoard.isKingAttacked(computer.getColor());
        }
    }

    public Piece computerTurn() {
        List<ChessPair<Position, Piece>> computerPieces = computer.getOwnedPieces();
        Random rand = new Random();

        while (true) {
            int nr = computerPieces.size();
            // choose a random piece
            int index = rand.nextInt(nr);

            ChessPair<Position, Piece> piecePair = computerPieces.get(index);
            Position from = piecePair.getKey();
            Piece piece = piecePair.getValue();

            List<Position> possibleMoves = piece.getPossibleMoves(gameBoard);

            if (possibleMoves.isEmpty()) {
                continue;
            }

            // lista de mutari valide pentru piesa curenta
            List<Position> validDestinations = new ArrayList<>();
            for (Position to : possibleMoves) {
                if (gameBoard.isValidMove(from, to)) {
                    validDestinations.add(to);
                }
            }
            // daca sunt mutari valide
            if (!validDestinations.isEmpty()) {
                int moveIndex = rand.nextInt(validDestinations.size());
                Position to = validDestinations.get(moveIndex);
                Piece capturedPiece = computer.makeMove(from, to, gameBoard);

                if (capturedPiece != null) {
                    player.removePair(to, capturedPiece);
                    notifyPieceCaptured(capturedPiece);
                }
                addMove(computer, from, to, capturedPiece);

                return gameBoard.getPieceAt(to);
            }
        }
    }

    public Piece playerTurn(Position from, Position to) {
        Piece capturedPiece = player.makeMove(from, to, gameBoard);
        if (capturedPiece != null) {
            computer.removePair(to, capturedPiece);
            notifyPieceCaptured(capturedPiece);
        }
        addMove(player, from, to, capturedPiece);

        return gameBoard.getPieceAt(to);
    }

    public boolean draw() {
        return inGameDraw() || staleMate();
    }

    public boolean inGameDraw() {
        int nrMoves = moveHistory.size();
        if (nrMoves < 9)
            return false;

        Move m1 = moveHistory.get(nrMoves - 1);
        Move m3 = moveHistory.get(nrMoves - 3);
        Move m5 = moveHistory.get(nrMoves - 5);
        Move m7 = moveHistory.get(nrMoves - 7);
        Move m9 = moveHistory.get(nrMoves - 9);

        boolean playerRepeats = m1.equals(m5) && m5.equals(m9) && m3.equals(m7);

        Move c2 = moveHistory.get(nrMoves - 2);
        Move c4 = moveHistory.get(nrMoves - 4);
        Move c6 = moveHistory.get(nrMoves - 6);
        Move c8 = moveHistory.get(nrMoves - 8);

        boolean opponentRepeats = c2.equals(c6) && c4.equals(c8);

        return playerRepeats && opponentRepeats;
    }

    public boolean staleMate() {
        // player is in staleMate
        boolean playerStaleMate = true;
        for (ChessPair<Position, Piece> dummy : player.getOwnedPieces()) {
            Piece currentPiece = dummy.getValue();
            Position currentPos = dummy.getKey();
            for (Position dummyPos : currentPiece.getPossibleMoves(gameBoard)) {
                if (gameBoard.isValidMove(currentPos, dummyPos)) {
                    playerStaleMate = false;
                    break;
                }
            }
            if (!playerStaleMate) break;
        }
        playerStaleMate = playerStaleMate && !(gameBoard.isKingAttacked(player.getColor()));

        // computer is in StaleMate
        boolean computerStaleMate = true;
        for (ChessPair<Position, Piece> dummy : computer.getOwnedPieces()) {
            Piece currentPiece = dummy.getValue();
            Position currentPos = dummy.getKey();
            for (Position dummyPos : currentPiece.getPossibleMoves(gameBoard)) {
                if (gameBoard.isValidMove(currentPos, dummyPos)) {
                    computerStaleMate = false;
                    break;
                }
            }
            if(!computerStaleMate)
                break;
        }
        computerStaleMate = computerStaleMate && !(gameBoard.isKingAttacked(computer.getColor()));

        return playerStaleMate || computerStaleMate;
    }

    public void addMove(Player p, Position from, Position to, Piece capturedPiece) {
        Move move = new Move(p.color, from, to, capturedPiece);
        moveHistory.add(move);
        notifyMoveMade(move);
    }
}
