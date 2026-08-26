import javax.swing.*;
import java.awt.*;


public class LoginPanel extends JPanel {
    private Main app;
    private CardLayout rightLayout;
    private JPanel rightContainer;

    public LoginPanel(Main app) {
        this.app = app;
        setLayout(new BorderLayout());

        JPanel leftPanel = new JPanel(new GridBagLayout());
        leftPanel.setBackground(new Color(28, 36, 48));
        JLabel brandLabel = new JLabel("<html><div style='text-align: center;'>Chess Master<br><small>Experience the Art of Strategy</small></div></html>");
        brandLabel.setForeground(Color.WHITE);
        brandLabel.setFont(new Font("Serif", Font.ITALIC, 32));
        leftPanel.add(brandLabel);

        rightLayout = new CardLayout();
        rightContainer = new JPanel(rightLayout);

        rightContainer.add(createLoginForm(), "LOGIN_FORM");
        rightContainer.add(createRegisterForm(), "REGISTER_FORM");

        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, leftPanel, rightContainer);
        splitPane.setDividerLocation(400);
        splitPane.setEnabled(false);
        splitPane.setDividerSize(0);

        add(splitPane, BorderLayout.CENTER);
    }

    private JPanel createLoginForm() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(BorderFactory.createEmptyBorder(100, 50, 100, 50));
        panel.setBackground(Color.WHITE);

        JTextField emailField = new JTextField(15);
        JPasswordField passField = new JPasswordField(15);
        emailField.setMaximumSize(new Dimension(350, 35));
        passField.setMaximumSize(new Dimension(350, 35));
        JButton loginBtn = new JButton("Sign In");
        JButton goToRegisterBtn = new JButton("Create New Account");

        loginBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        goToRegisterBtn.setAlignmentX(Component.CENTER_ALIGNMENT);


        JLabel welcomeLabel = new JLabel("Welcome Back");
        welcomeLabel.setFont(new Font("Serif", Font.BOLD, 28));
        welcomeLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        panel.add(welcomeLabel);
        panel.add(Box.createRigidArea(new Dimension(0, 20)));

        JLabel emailLabel = new JLabel("EMAIL");
        emailLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        panel.add(emailLabel);
        panel.add(emailField);
        panel.add(Box.createRigidArea(new Dimension(0, 15)));

        JLabel passLabel = new JLabel("PASSWORD:");
        passLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        panel.add(passLabel);
        panel.add(passField);

        panel.add(Box.createRigidArea(new Dimension(0, 20)));
        panel.add(loginBtn);
        panel.add(Box.createRigidArea(new Dimension(0, 10)));
        panel.add(goToRegisterBtn);


        goToRegisterBtn.addActionListener(e -> rightLayout.show(rightContainer, "REGISTER_FORM"));
        loginBtn.addActionListener(e -> {
            String email = emailField.getText();
            String password = new String(passField.getPassword());

            boolean found = false;
            for (User user : app.getUsers()) {
                if (user.getEmail().equals(email) && user.getPassword().equals(password)) {
                    app.setCurrentUser(user);

                    app.getMainMenuPanel().updateUserData();
                    app.write();
                    app.showScreen("MAIN_MENU");
                    found = true;
                    break;
                }
            }
            if (!found) {
                JOptionPane.showMessageDialog(this, "Invalid sign-in credentials!", "Error", JOptionPane.ERROR_MESSAGE);
            }
        });
        return panel;
    }

    private JPanel createRegisterForm() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(BorderFactory.createEmptyBorder(100, 50, 100, 50));
        panel.setBackground(Color.WHITE);

        JTextField newEmailField = new JTextField(15);
        JPasswordField newPassField = new JPasswordField(15);
        JPasswordField confirmPassField = new JPasswordField(15);
        JButton registerBtn = new JButton("Register Now");
        JButton backBtn = new JButton("Back to Login");

        newEmailField.setMaximumSize(new Dimension(350, 35));
        newPassField.setMaximumSize(new Dimension(350, 35));
        confirmPassField.setMaximumSize(new Dimension(350, 35));


        JLabel newAccountLabel = new JLabel("Create New Account");
        newAccountLabel.setFont(new Font("Serif", Font.BOLD, 28));
        panel.add(newAccountLabel);
        panel.add(Box.createRigidArea(new Dimension(0, 20)));
        panel.add(new JLabel("NAME/EMAIL:"));
        panel.add(newEmailField);
        panel.add(Box.createRigidArea(new Dimension(0, 10)));

        panel.add(new JLabel("PASSWORD:"));
        panel.add(newPassField);
        panel.add(Box.createRigidArea(new Dimension(0, 10)));

        panel.add(new JLabel("CONFIRM PASSWORD:"));
        panel.add(confirmPassField);
        panel.add(Box.createRigidArea(new Dimension(0, 20)));
        panel.add(registerBtn);
        panel.add(Box.createRigidArea(new Dimension(0, 10)));
        panel.add(backBtn);

        backBtn.addActionListener(e -> rightLayout.show(rightContainer, "LOGIN_FORM"));

        registerBtn.addActionListener(e -> {
            String p1 = new String(newPassField.getPassword());
            String p2 = new String(confirmPassField.getPassword());
            if (p1.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Password cannot be empty!", "Error", JOptionPane.ERROR_MESSAGE);
            } else if (p1.equals(p2)) {
                app.newAccount(newEmailField.getText(), p1);
                JOptionPane.showMessageDialog(this, "Account created successfully!");
                rightLayout.show(rightContainer, "LOGIN_FORM");
            } else {
                JOptionPane.showMessageDialog(this, "Passwords don't match!", "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        return panel;
    }

}
