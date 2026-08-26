import GameFlow.Game;
import GameFlow.Move;
import Utils.Colors;
import Utils.Piece;
import Utils.Position;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class ActiveGamesPanel extends JPanel {
    private Main app;
    private JTabbedPane tabbedPane;

    public ActiveGamesPanel(Main app) {
        this.app = app;
        setLayout(new BorderLayout());
        setBackground(new Color(18, 24, 34));

        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(new Color(18, 24, 34));
        headerPanel.setBorder(new EmptyBorder(10, 20, 10, 20));

        JLabel titleLabel = new JLabel("Active Games");
        titleLabel.setForeground(Color.WHITE);
        titleLabel.setFont(new Font("Serif", Font.BOLD, 28));
        headerPanel.add(titleLabel, BorderLayout.WEST);

        add(headerPanel, BorderLayout.NORTH);

        tabbedPane = new JTabbedPane();
        tabbedPane.setBackground(new Color(28, 36, 48));
        tabbedPane.setForeground(Color.WHITE);
        tabbedPane.setFont(new Font("Serif", Font.PLAIN, 14));

        add(tabbedPane, BorderLayout.CENTER);
    }

    public void loadGames() {
        tabbedPane.removeAll();

        java.util.List<Game> games = app.getCurrentUser().getActiveGames();

        if (games.isEmpty()) {
            JPanel emptyPanel = new JPanel(new GridBagLayout());
            emptyPanel.setBackground(new Color(28, 36, 48));
            JLabel emptyLabel = new JLabel("No active games found.");
            emptyLabel.setForeground(Color.GRAY);
            emptyLabel.setFont(new Font("Serif", Font.BOLD, 20));
            emptyPanel.add(emptyLabel);
            tabbedPane.addTab("Info", emptyPanel);
        } else {
            for (Game game : games) {
                JPanel gamePanel = createGameTab(game);
                tabbedPane.addTab("Game #" + game.gameId, gamePanel);
            }
        }
    }

    private JPanel createGameTab(Game game) {
        JPanel panel = new JPanel(new BorderLayout(20, 20));
        panel.setBackground(new Color(28, 36, 48));
        panel.setBorder(new EmptyBorder(20, 20, 20, 20));

        JPanel statsPanel = new JPanel(new GridLayout(2, 1, 0, 10));
        statsPanel.setOpaque(false);

        JLabel playerLabel = new JLabel(String.format("Player (%s) - Points: %d",
                game.player.getColor(), game.player.getPoints()));
        playerLabel.setForeground(Color.WHITE);
        playerLabel.setFont(new Font("Serif", Font.BOLD, 16));

        JLabel cpuLabel = new JLabel(String.format("Computer (%s) - Points: %d",
                game.computer.getColor(), game.computer.getPoints()));
        cpuLabel.setForeground(Color.LIGHT_GRAY);
        cpuLabel.setFont(new Font("Serif", Font.BOLD, 16));

        statsPanel.add(playerLabel);
        statsPanel.add(cpuLabel);

        JPanel centerPanel = new JPanel(new GridLayout(1, 2, 20, 0));
        centerPanel.setOpaque(false);

        JPanel boardPreview = createStaticBoard(game);

        JTextArea historyArea = new JTextArea();
        historyArea.setEditable(false);
        historyArea.setFont(new Font("Serif", Font.PLAIN, 14));
        int moveNum = 1;
        for (Move m : game.moveHistory) {
            historyArea.append(moveNum + ". " + m.toString() + "\n");
            moveNum++;
        }
        JScrollPane historyScroll = new JScrollPane(historyArea);
        historyScroll.setBorder(BorderFactory.createTitledBorder("Move History"));

        centerPanel.add(boardPreview);
        centerPanel.add(historyScroll);


        JPanel actionsPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        actionsPanel.setOpaque(false);

        JButton resumeBtn = new JButton("Continue Game");
        resumeBtn.setBackground(new Color(34, 197, 94));
        resumeBtn.setForeground(Color.WHITE);
        resumeBtn.setFocusPainted(false);

        JButton deleteBtn = new JButton("Delete Game");
        deleteBtn.setBackground(new Color(220, 38, 38));
        deleteBtn.setForeground(Color.WHITE);
        deleteBtn.setFocusPainted(false);

        JButton backBtn = new JButton("Back to Menu");
        backBtn.setBackground(new Color(45, 55, 72));
        backBtn.setForeground(Color.WHITE);
        backBtn.setFocusPainted(false);
        backBtn.addActionListener(e -> app.showScreen("MAIN_MENU"));

        resumeBtn.addActionListener(e -> {
            app.resumeGame(game);
        });

        deleteBtn.addActionListener(e -> {
            int confirm = JOptionPane.showConfirmDialog(this,
                    "Are you sure you want to delete Game #" + game.gameId + "?",
                    "Confirm Delete", JOptionPane.YES_NO_OPTION);

            if (confirm == JOptionPane.YES_OPTION) {
                app.removeGamePair(game.gameId);
                app.getCurrentUser().removeGame(game);
                app.getMainMenuPanel().updateUserData();
                app.setCurrentGame(null);
                app.write();

                loadGames();

                if (tabbedPane.getTabCount() == 0 || (tabbedPane.getTabCount() == 1 && tabbedPane.getTitleAt(0).equals("Info"))) {
                    JOptionPane.showMessageDialog(app, "No more active games.");
                    app.showScreen("MAIN_MENU");
                }
            }
        });

        actionsPanel.add(backBtn);
        actionsPanel.add(deleteBtn);
        actionsPanel.add(resumeBtn);

        panel.add(statsPanel, BorderLayout.NORTH);
        panel.add(centerPanel, BorderLayout.CENTER);
        panel.add(actionsPanel, BorderLayout.SOUTH);

        return panel;
    }

    private JPanel createStaticBoard(Game game) {
        JPanel board = new JPanel(new GridLayout(8, 8));
        boolean isWhitePlayer = game.player.getColor() == Colors.WHITE;

        for (int i = 0; i < 8; i++) {
            for (int j = 0; j < 8; j++) {
                int rowIdx = isWhitePlayer ? i : (7 - i);
                int colIdx = isWhitePlayer ? j : (7 - j);

                JPanel square = new JPanel(new BorderLayout());
                if ((rowIdx + colIdx) % 2 == 0) square.setBackground(new Color(239, 197, 156));
                else square.setBackground(new Color(172, 122, 81));

                Position pos = new Position((char)('A' + colIdx), 8 - rowIdx);
                Piece p = game.gameBoard.getPieceAt(pos);

                if (p != null) {
                    JLabel pieceLabel = new JLabel(getUnicodePiece(p), SwingConstants.CENTER);
                    pieceLabel.setFont(new Font("Serif", Font.PLAIN, 28));
                    pieceLabel.setForeground(p.getColor() == Colors.WHITE ? Color.WHITE : Color.BLACK);
                    square.add(pieceLabel, BorderLayout.CENTER);
                }
                board.add(square);
            }
        }
        return board;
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
}