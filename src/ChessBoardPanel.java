import GameFlow.Board;
import GameFlow.Game;
import GameFlow.Move;
import GameFlow.Player;
import Utils.Colors;
import Utils.GameObserver;
import Utils.Piece;
import Utils.Position;

import javax.swing.*;
import java.awt.*;
import java.util.List;

public class ChessBoardPanel extends JPanel implements GameObserver {
    private Main app;
    private JButton[][] squares = new JButton[8][8];
    private Position selectedPosition = null;

    public ChessBoardPanel(Main app) {
        this.app = app;
        setLayout(new GridLayout(8, 8));
        initializeButtons();
    }

    private void initializeButtons() {
        for (int row = 0; row < 8; row++) {
            for (int col = 0; col < 8; col++) {
                squares[row][col] = new JButton();
                if ((row + col) % 2 == 0) squares[row][col].setBackground(new Color(239, 197, 156));
                else squares[row][col].setBackground(new Color(172, 122, 81));

                squares[row][col].setMargin(new Insets(0, 0, 0, 0));
                squares[row][col].setHorizontalAlignment(SwingConstants.CENTER);
                squares[row][col].setVerticalAlignment(SwingConstants.CENTER);
                squares[row][col].setFocusPainted(false);

                int i = row;
                int j = col;

                squares[row][col].addActionListener(e -> {
                    boolean isWhitePersp = (app.getGame().player.getColor() == Colors.WHITE);

                    int rowIdx = isWhitePersp ? i : (7 - i);
                    int colIdx = isWhitePersp ? j : (7 - j);

                    Position clickPos = new Position((char)('A' + colIdx), 8 - rowIdx);
                    handleSquareClick(clickPos);
                });
                add(squares[row][col]);
            }
        }
    }

    private void handleSquareClick(Position clickedPos) {
        Game game = app.getGame();
        if (game == null) return;

        try {
            if (selectedPosition == null) {
                Piece piece = game.gameBoard.getPieceAt(clickedPos);
                if (piece != null && piece.getColor() == game.player.getColor()) {
                    selectedPosition = clickedPos;
                    highlightMoves(piece);
                }
            } else {
                Piece possiblePromotionPlayer = game.playerTurn(selectedPosition, clickedPos);
                app.checkForPromotionGUI(game, possiblePromotionPlayer, game.player.getColor(), 0);
                game.switchPlayer();
                game.checkGameState();
                selectedPosition = null;
                resetColors();

                if (app.getGame() != null) {
                    Piece promComp = game.computerTurn();
                    app.checkForPromotionGUI(game, promComp, game.computer.getColor(), 1);
                    updateBoardUI();

                    game.switchPlayer();
                    game.checkGameState();

                }
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage());
            selectedPosition = null;
            resetColors();
        }
    }

    @Override
    public void onMoveMade(Move move) {
        updateBoardUI();
    }

    @Override
    public void onPieceCaptured(Piece piece) {
        return;
    }

    @Override
    public void onPlayerSwitch(Player p) {
        return;
    }

    public void updateBoardUI() {
        Game game = app.getGame();
        if (game == null) return;

        Board board = game.gameBoard;
        boolean isWhite = (game.player.getColor() == Colors.WHITE);

        for (int i = 0; i < 8; i++) {
            for (int j = 0; j < 8; j++) {
                int rowIdx = isWhite ? i : (7 - i);
                int colIdx = isWhite ? j : (7 - j);

                Position pos = new Position((char)('A' + colIdx), 8 - rowIdx);
                Piece p = board.getPieceAt(pos);

                JButton btn = squares[i][j];

                if (p != null) {
                    btn.setText(getUnicodePiece(p));
                    btn.setFont(new Font("Serif", Font.PLAIN, 40));
                    btn.setForeground(p.getColor() == Colors.WHITE ? Color.WHITE : Color.BLACK);
                } else {
                    btn.setText("");
                }
            }
        }
    }

    private String getUnicodePiece(Piece p) {
        char type = p.type();
        boolean isWhite = p.getColor() == Colors.WHITE;
        return switch (type) {
            case 'P' -> isWhite ? "\u2659" : "\u265F";
            case 'R' -> isWhite ? "\u2656" : "\u265C";
            case 'N' -> isWhite ? "\u2658" : "\u265E";
            case 'B' -> isWhite ? "\u2657" : "\u265D";
            case 'Q' -> isWhite ? "\u2655" : "\u265B";
            case 'K' -> isWhite ? "\u2654" : "\u265A";
            default -> String.valueOf(type);
        };
    }

    private void highlightMoves(Piece piece) {
        resetColors();
        boolean isWhite = (app.getGame().player.getColor() == Colors.WHITE);

        List<Position> moves = piece.getPossibleMoves(app.getGame().gameBoard);
        for (Position pos : moves) {
            if (app.getGame().gameBoard.isValidMove(selectedPosition, pos)) {
                int rowIdx = 8 - pos.y;
                int colIdx = pos.x - 'A';

                int i = isWhite ? rowIdx : (7 - rowIdx);
                int j = isWhite ? colIdx : (7 - colIdx);

                squares[i][j].setBackground(new Color(173, 216, 230));
                squares[i][j].setBorder(BorderFactory.createLineBorder(Color.CYAN, 2));
            }
        }
    }

    private void resetColors() {
        for (int row = 0; row < 8; row++) {
            for (int col = 0; col < 8; col++) {
                if ((row + col) % 2 == 0) squares[row][col].setBackground(new Color(239, 197, 156));
                else squares[row][col].setBackground(new Color(172, 122, 81));
                squares[row][col].setBorder(UIManager.getBorder("Button.border"));
            }
        }
    }
}