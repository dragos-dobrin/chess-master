import Utils.Colors;

import javax.swing.*;
import java.awt.*;


public class MainMenuPanel extends JPanel {
    private Main app;
    private JLabel pointsLabel;
    private JLabel gamesLabel;

    private JLabel nameLabel;
    private JLabel avatarCircle;

    public MainMenuPanel(Main app) {
        this.app = app;
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        setBackground(new Color(18, 24, 34));
        setBorder(BorderFactory.createEmptyBorder(20, 40, 20, 40));

        add(createHeaderPanel());
        add(Box.createRigidArea(new Dimension(0, 30)));

        add(createStatsDashboard());
        add(Box.createRigidArea(new Dimension(0, 40)));

        JButton newGameBtn = createMenuButton("New Game", new Color(34, 197, 94));
        JButton continueGameBtn = createMenuButton("Continue Game", Color.blue);
        JButton logoutBtn = createMenuButton("Logout", new Color(220, 38, 38));

        add(newGameBtn);
        add(Box.createRigidArea(new Dimension(0, 20)));
        add(continueGameBtn);
        add(Box.createRigidArea(new Dimension(0, 20)));
        add(logoutBtn);

        newGameBtn.addActionListener(e -> {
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

        logoutBtn.addActionListener(e -> {
            app.setCurrentUser(null);
            app.showScreen("LOGIN");
        });

        continueGameBtn.addActionListener(e -> {
            if (app.getCurrentUser() == null || app.getCurrentUser().getActiveGames().isEmpty()) {
                JOptionPane.showMessageDialog(this,
                        "No active games found.",
                        "Info", JOptionPane.INFORMATION_MESSAGE);
            } else {
                app.getActiveGamesPanel().loadGames();
                app.showScreen("ACTIVE_GAMES");
            }
        });
    }

    private JPanel createHeaderPanel() {
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        header.setMaximumSize(new Dimension(1000, 60));

        JPanel leftPanel = getJPanel();

        JPanel rightPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        rightPanel.setOpaque(false);


        nameLabel = new JLabel("Guest ");
        nameLabel.setForeground(Color.WHITE);
        nameLabel.setFont(new Font("Serif", Font.BOLD, 14));


        avatarCircle = new JLabel("G", SwingConstants.CENTER);
        avatarCircle.setPreferredSize(new Dimension(35, 35));
        avatarCircle.setOpaque(true);
        avatarCircle.setBackground(new Color(34, 197, 94));
        avatarCircle.setForeground(Color.white);
        avatarCircle.setFont(new Font("Serif", Font.BOLD, 16));

        rightPanel.add(nameLabel);
        rightPanel.add(avatarCircle);

        header.add(leftPanel, BorderLayout.WEST);
        header.add(rightPanel, BorderLayout.EAST);

        return header;
    }

    private static JPanel getJPanel() {
        JPanel leftPanel = new JPanel();
        leftPanel.setLayout(new BoxLayout(leftPanel, BoxLayout.Y_AXIS));
        leftPanel.setOpaque(false);

        JLabel titleLabel = new JLabel("Chess Master");
        titleLabel.setFont(new Font("Serif", Font.BOLD, 22));
        titleLabel.setForeground(Color.WHITE);

        JLabel subtitleLabel = new JLabel("Main Menu");
        subtitleLabel.setFont(new Font("Serif", Font.PLAIN, 12));
        subtitleLabel.setForeground(Color.GRAY);

        leftPanel.add(titleLabel);
        leftPanel.add(subtitleLabel);
        return leftPanel;
    }

    private JPanel createStatsDashboard() {
        JPanel dashboard = new JPanel(new GridLayout(1, 2, 20, 0));
        dashboard.setOpaque(false);
        dashboard.setMaximumSize(new Dimension(1000, 100));

        String pts = (app.getCurrentUser() != null) ? String.valueOf(app.getCurrentUser().getPoints()) : "0";
        String games = (app.getCurrentUser() != null) ? String.valueOf(app.getCurrentUser().getNrOfActiveGames()) : "0";

        JPanel ptsCard = createStatCard("★", pts, "Total Points", new Color(234, 179, 8));
        JPanel gamesCard = createStatCard("♟", games, "Active Games", new Color(34, 197, 94));

        pointsLabel = (JLabel) ptsCard.getComponent(0);
        gamesLabel = (JLabel) gamesCard.getComponent(0);

        dashboard.add(ptsCard);
        dashboard.add(gamesCard);
        return dashboard;
    }

    public void updateUserData() {
        if (app.getCurrentUser() != null) {
            String email = app.getCurrentUser().getEmail();
            String userName = email.split("@")[0];

            pointsLabel.setText("<html><font color='#ffd700'>★</font> " + app.getCurrentUser().getPoints() + "</html>");
            gamesLabel.setText("<html><font color='#4caf50'>♟</font> " + app.getCurrentUser().getNrOfActiveGames() + "</html>");

            nameLabel.setText(userName + " ");
            avatarCircle.setText(userName.substring(0, 1).toUpperCase());

            this.revalidate();
            this.repaint();
        }
    }

    private JPanel createStatCard(String icon, String value, String title, Color iconColor) {
        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(new Color(28, 36, 48));
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(45, 55, 72), 1),
                BorderFactory.createEmptyBorder(10, 20, 10, 20)
        ));

        JLabel valLabel = new JLabel("<html><font color='" + toHex(iconColor) + "'>" + icon + "</font> " + value + "</html>");
        valLabel.setFont(new Font("Serif", Font.BOLD, 24));
        valLabel.setForeground(Color.WHITE);
        valLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel descLabel = new JLabel(title);
        descLabel.setFont(new Font("Serif", Font.PLAIN, 12));
        descLabel.setForeground(Color.GRAY);
        descLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        card.add(valLabel);
        card.add(descLabel);

        return card;
    }

    private String toHex(Color c) {
        return String.format("#%02x%02x%02x", c.getRed(), c.getGreen(), c.getBlue());
    }

    private JButton createMenuButton(String text, Color leftBorderColor) {
        JButton btn = new JButton(text);
        btn.setMaximumSize(new Dimension(1000, 50));
        btn.setAlignmentX(Component.CENTER_ALIGNMENT);
        btn.setFont(new Font("Serif", Font.BOLD, 16));
        btn.setBackground(new Color(45, 55, 72));
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 5, 0, 0, leftBorderColor),
                BorderFactory.createEmptyBorder(10, 20, 10, 20)
        ));
        return btn;
    }
}
