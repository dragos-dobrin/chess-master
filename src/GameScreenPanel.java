import GameFlow.Move;
import GameFlow.Player;
import Utils.Colors;
import Utils.GameObserver;
import Utils.Piece;

import javax.swing.*;
import java.awt.*;
import java.util.List;

public class GameScreenPanel extends JPanel implements GameObserver {
    private Main app;
    private ChessBoardPanel boardPanel;
    private JTextArea historyArea;
    private JLabel scoreLabel;
    private JLabel turnLabel;
    private JTextArea yourCapturesArea;
    private JTextArea opponentCapturesArea;
    private int moveCount = 1;

    public GameScreenPanel(Main app) {
        this.app = app;
        this.boardPanel = new ChessBoardPanel(app);
        setLayout(new BorderLayout(15, 15));
        setBackground(new Color(18, 24, 34));

        add(createTopBar(), BorderLayout.NORTH);
        add(createHistoryPanel(), BorderLayout.WEST);
        add(boardPanel, BorderLayout.CENTER);
        add(createDashboardPanel(), BorderLayout.EAST);
    }

    private JPanel createTopBar() {
        JPanel bar = new JPanel(new BorderLayout());
        bar.setOpaque(false);
        bar.setPreferredSize(new Dimension(0, 50));

        JLabel title = new JLabel("Chess Master");
        title.setForeground(Color.WHITE);
        title.setFont(new Font("Serif", Font.BOLD, 22));

        turnLabel = new JLabel("● Your turn", SwingConstants.CENTER);
        turnLabel.setForeground(new Color(34, 197, 94));
        turnLabel.setFont(new Font("Serif", Font.BOLD, 16));

        scoreLabel = new JLabel("★ 0 pts");
        scoreLabel.setForeground(new Color(234, 179, 8));
        scoreLabel.setFont(new Font("Serif", Font.BOLD, 18));

        bar.add(title, BorderLayout.WEST);
        bar.add(turnLabel, BorderLayout.CENTER);
        bar.add(scoreLabel, BorderLayout.EAST);
        return bar;
    }

    private JPanel createHistoryPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setPreferredSize(new Dimension(200, 0));
        panel.setBackground(new Color(28, 36, 48));
        panel.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(Color.GRAY), "Move History", 0, 0, null, Color.WHITE));

        historyArea = new JTextArea();
        historyArea.setBackground(new Color(28, 36, 48));
        historyArea.setForeground(Color.WHITE);
        historyArea.setFont(new Font("Serif", Font.PLAIN, 14));
        historyArea.setEditable(false);

        JScrollPane scroll = new JScrollPane(historyArea);
        scroll.setBorder(null);
        panel.add(scroll, BorderLayout.CENTER);
        return panel;
    }

    private JPanel createDashboardPanel() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setPreferredSize(new Dimension(250, 0));
        panel.setOpaque(false);

        JPanel captures = new JPanel(new GridLayout(4, 1));
        captures.setBackground(new Color(28, 36, 48));
        captures.setBorder(BorderFactory.createTitledBorder(null, "Captured Pieces", 0, 0, null, Color.WHITE));

        captures.add(new JLabel("Your captures:", SwingConstants.LEFT)).setForeground(Color.GRAY);
        yourCapturesArea = new JTextArea();
        yourCapturesArea.setLineWrap(true);
        yourCapturesArea.setWrapStyleWord(true);
        yourCapturesArea.setEditable(false);
        yourCapturesArea.setOpaque(false);
        yourCapturesArea.setForeground(Color.WHITE);
        yourCapturesArea.setFont(new Font("Serif", Font.PLAIN, 20));
        captures.add(yourCapturesArea);

        captures.add(new JLabel("Opponent's captures:", SwingConstants.LEFT)).setForeground(Color.GRAY);
        opponentCapturesArea = new JTextArea();
        opponentCapturesArea.setLineWrap(true);
        opponentCapturesArea.setWrapStyleWord(true);
        opponentCapturesArea.setEditable(false);
        opponentCapturesArea.setOpaque(false);
        opponentCapturesArea.setForeground(Color.white);
        opponentCapturesArea.setFont(new Font("Serif", Font.PLAIN, 20));
        captures.add(opponentCapturesArea);

        JPanel buttons = new JPanel(new GridLayout(3, 1, 0, 10));
        buttons.setOpaque(false);

        JButton resignBtn = createStyledButton("Resign", new Color(234, 179, 8));
        JButton saveBtn = createStyledButton("Save & Exit", new Color(34, 197, 94));
        JButton backBtn = createStyledButton("Delete game & exit", new Color(220, 38, 38));

        backBtn.addActionListener(e -> {
            int confirm = JOptionPane.showConfirmDialog(this,
                    "Are you sure you want to delete this game?",
                    "Confirm Delete", JOptionPane.YES_NO_OPTION);

            if (confirm == JOptionPane.YES_OPTION) {
                app.removeGamePair(app.getGame().gameId);
                app.getCurrentUser().removeGame(app.getGame());
                app.getMainMenuPanel().updateUserData();
                app.setCurrentGame(null);
                app.showScreen("MAIN_MENU");
                app.write();
            }
        });
        saveBtn.addActionListener(e -> {
            JOptionPane.showMessageDialog(this, "Game saved!");
            app.getMainMenuPanel().updateUserData();
            app.write();
            app.showScreen("MAIN_MENU");
        });

        resignBtn.addActionListener(e -> {
            int confirm = JOptionPane.showConfirmDialog(
                    this,
                    "Are you sure you want to resign?",
                    "Confirm Resign",
                    JOptionPane.YES_NO_OPTION
            );

            if (confirm == JOptionPane.YES_OPTION) {
                app.getGame().resign();
            }
        });

        buttons.add(resignBtn);
        buttons.add(saveBtn);
        buttons.add(backBtn);

        panel.add(captures);
        panel.add(Box.createVerticalGlue());
        panel.add(buttons);

        return panel;
    }

    private JButton createStyledButton(String text, Color bg) {
        JButton b = new JButton(text);
        b.setBackground(bg);
        b.setForeground(Color.WHITE);
        b.setFocusPainted(false);
        b.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        return b;
    }

    public ChessBoardPanel getBoardPanel() { return boardPanel; }

    public void updateUIElements() {
        scoreLabel.setText("★ 0 pts");
        turnLabel.setText("● Your turn");

        historyArea.setText("");
        moveCount = 1;

        yourCapturesArea.setText("");
        opponentCapturesArea.setText("");
    }

    @Override
    public void onMoveMade(Move move) {
        String moveText = moveCount + ". " + move.toString() + "\n";
        historyArea.append(moveText);
        moveCount++;
    }

    @Override
    public void onPieceCaptured(Piece piece) {
        int score = app.getGame().player.getPoints();
        scoreLabel.setText("★ " + score + " pts");

        String symbol = getUnicodePiece(piece);
        Colors myColor = app.getGame().player.getColor();

        if (piece.getColor() != myColor) {
            yourCapturesArea.append(symbol + " ");
        } else {
            opponentCapturesArea.append(symbol + " ");
        }
    }

    @Override
    public void onPlayerSwitch(Player currentPlayer) {
            turnLabel.setText("● Your turn");
            turnLabel.setForeground(new Color(34, 197, 94));
    }

    private String getUnicodePiece(Piece p) {
        char type = p.type();
        boolean isWhite = p.getColor() == Colors.WHITE;
        switch (type) {
            case 'P': return isWhite ? "\u2659" : "\u265F";
            case 'R': return isWhite ? "\u2656" : "\u265C";
            case 'N': return isWhite ? "\u2658" : "\u265E";
            case 'B': return isWhite ? "\u2657" : "\u265D";
            case 'Q': return isWhite ? "\u2655" : "\u265B";
            case 'K': return isWhite ? "\u2654" : "\u265A";
            default: return String.valueOf(type);
        }
    }

    public void restoreHistory(List<Move> history) {
        historyArea.setText("");
        moveCount = 1;

        for (Move m : history) {
            onMoveMade(m);
        }
    }

    public void restoreCapturedPieces(List<Piece> playerCapturedPieces, List<Piece> computerCapturedPieces) {
        if (playerCapturedPieces != null) {
            for (Piece piece : playerCapturedPieces)
                onPieceCaptured(piece);
        }

        if (computerCapturedPieces != null) {
            for (Piece piece : computerCapturedPieces)
                onPieceCaptured(piece);
        }
    }
}
