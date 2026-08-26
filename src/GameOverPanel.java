import Utils.Colors;

import javax.swing.*;
import java.awt.*;

public class GameOverPanel extends JPanel {
    private Main app;
    private JLabel statusLabel;
    private JLabel pointsLabel;

    public GameOverPanel(Main app) {
        this.app = app;
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        setBackground(new Color(18, 24, 34));
        setBorder(BorderFactory.createEmptyBorder(50, 50, 50, 50));

        statusLabel = new JLabel("VICTORY!", SwingConstants.CENTER);
        statusLabel.setFont(new Font("Serif", Font.BOLD, 48));
        statusLabel.setForeground(new Color(234, 179, 8));
        statusLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JPanel pointsCard = new JPanel();
        pointsCard.setLayout(new BoxLayout(pointsCard, BoxLayout.Y_AXIS));
        pointsCard.setBackground(new Color(28, 36, 48));
        pointsCard.setMaximumSize(new Dimension(300, 150));
        pointsCard.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        pointsLabel = new JLabel("+0", SwingConstants.CENTER);
        pointsLabel.setFont(new Font("Serif", Font.BOLD, 36));
        pointsLabel.setForeground(new Color(76, 175, 80));
        pointsLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel descLabel = new JLabel("Points earned this game");
        descLabel.setForeground(Color.GRAY);
        descLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        pointsCard.add(pointsLabel);
        pointsCard.add(Box.createRigidArea(new Dimension(0, 10)));
        pointsCard.add(descLabel);

        JButton playAgainBtn = createStyledButton("Play Again", new Color(76, 175, 80));
        JButton exitBtn = createStyledButton("Back to main menu", new Color(45, 55, 72));

        playAgainBtn.addActionListener(e -> {
            String[] options = {"White", "Black"};
            int choice = JOptionPane.showOptionDialog(
                    this, "Choose your color:", "New Game",
                    JOptionPane.DEFAULT_OPTION, JOptionPane.QUESTION_MESSAGE,
                    null, options, options[0]
            );
            if (choice != -1) {
                Colors selectedColor = (choice == 0) ? Colors.WHITE : Colors.BLACK;
                app.startNewGame(selectedColor);
            }
        });

        exitBtn.addActionListener(e -> {
            app.showScreen("MAIN_MENU");
            }
        );

        add(Box.createVerticalGlue());
        add(statusLabel);
        add(Box.createRigidArea(new Dimension(0, 40)));
        add(pointsCard);
        add(Box.createRigidArea(new Dimension(0, 40)));
        add(playAgainBtn);
        add(Box.createRigidArea(new Dimension(0, 15)));
        add(exitBtn);
        add(Box.createVerticalGlue());
    }

    public void setData(String status, int points) {
        statusLabel.setText(status);
        pointsLabel.setText("+" + points);
        if (status.equals("LOSS")) {
            statusLabel.setForeground(new Color(220, 38, 38));
            pointsLabel.setForeground(Color.ORANGE);
        } else if (status.equals("RESIGNED")) {
            statusLabel.setForeground(new Color(220, 38, 38));
            pointsLabel.setForeground(Color.orange);
        }
        else {
            statusLabel.setForeground(new Color(255, 215, 0));
            pointsLabel.setForeground(new Color(76, 175, 80));
        }
    }

    private JButton createStyledButton(String text, Color bg) {
        JButton b = new JButton(text);
        b.setMaximumSize(new Dimension(300, 50));
        b.setBackground(bg);
        b.setForeground(Color.WHITE);
        b.setFocusPainted(false);
        b.setAlignmentX(Component.CENTER_ALIGNMENT);
        return b;
    }
}