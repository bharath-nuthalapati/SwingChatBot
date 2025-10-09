package chat.ai.com;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class LoginPage extends JPanel {
    private final MainFrame mainFrame;
    private final UserManager userManager;

    private final JTextField usernameField = new JTextField(20);
    private final JPasswordField passwordField = new JPasswordField(20);
    private final JLabel statusLabel = new JLabel("Please log in or sign up.");
    private final JButton loginButton = new JButton("Login");
    private final JButton signupButton = new JButton("Sign Up");
    private final JButton guestButton = new JButton("Continue as Guest");

    public LoginPage(MainFrame mainFrame, UserManager userManager) {
        this.mainFrame = mainFrame;
        this.userManager = userManager;
        setLayout(new BorderLayout(20, 20));
        setBorder(new EmptyBorder(80, 80, 80, 80));
        setBackground(new Color(245, 245, 245)); // Light background
        setupUI();
        setupActions();
    }

    private void setupUI() {
        
        // Main Input Card Panel
        JPanel centerPanel = new JPanel();
        centerPanel.setLayout(new BoxLayout(centerPanel, BoxLayout.Y_AXIS));
        
        // FIX: Replaced TitledBorder with simple line border and padding
        centerPanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(Color.LIGHT_GRAY, 1),
            new EmptyBorder(20, 30, 20, 30)
        ));
        centerPanel.setBackground(Color.WHITE);
        
        // Title
        JLabel title = new JLabel("Welcome,AIChatBot");
        title.setFont(new Font("Arial", Font.BOLD, 24));
        title.setAlignmentX(Component.CENTER_ALIGNMENT);
        centerPanel.add(title);
        centerPanel.add(Box.createVerticalStrut(20));

        // Status Label
        statusLabel.setHorizontalAlignment(SwingConstants.CENTER);
        statusLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        centerPanel.add(statusLabel);
        centerPanel.add(Box.createVerticalStrut(15));
        
        // Username Input
        centerPanel.add(new JLabel("Username:"));
        centerPanel.add(usernameField);
        centerPanel.add(Box.createVerticalStrut(10));
        
        // Password Input
        centerPanel.add(new JLabel("Password:"));
        centerPanel.add(passwordField);
        centerPanel.add(Box.createVerticalStrut(20));
        
        // Action Buttons (Login/Signup)
        JPanel actionButtonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 0));
        actionButtonPanel.setBackground(Color.WHITE);
        
        // Apply blue background style 
        loginButton.setBackground(new Color(60, 140, 255));
        // FIX: Set foreground color to BLACK
        loginButton.setForeground(Color.BLACK);
        signupButton.setBackground(new Color(60, 140, 255));
        // FIX: Set foreground color to BLACK
        signupButton.setForeground(Color.BLACK);
        
        actionButtonPanel.add(loginButton);
        actionButtonPanel.add(signupButton);

        centerPanel.add(actionButtonPanel);
        centerPanel.add(Box.createVerticalStrut(15));
        
        // Guest Button
        guestButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        centerPanel.add(guestButton);

        add(centerPanel, BorderLayout.CENTER);
    }

    private void setupActions() {
        loginButton.addActionListener(e -> attemptLogin());
        signupButton.addActionListener(e -> attemptSignup());
        
        // Clicking "Continue as Guest" navigates to chat page with null userId
        guestButton.addActionListener(e -> mainFrame.showChat(null));
        
        // Allow pressing Enter in the password field to trigger login
        passwordField.addActionListener(e -> attemptLogin());
    }

    private void attemptLogin() {
        String username = usernameField.getText();
        String password = new String(passwordField.getPassword());

        if (username.isBlank() || password.isBlank()) {
            statusLabel.setText("Username and password cannot be empty.");
            return;
        }

        userManager.loginUser(username, password)
            .ifPresentOrElse(
                userId -> {
                    statusLabel.setText("Login successful for " + username + ".");
                    clearFields();
                    mainFrame.showChat(userId);
                },
                () -> statusLabel.setText("Login failed. Invalid credentials.")
            );
    }

    private void attemptSignup() {
        String username = usernameField.getText();
        String password = new String(passwordField.getPassword());
        
        if (username.isBlank() || password.isBlank()) {
            statusLabel.setText("Username and password cannot be empty.");
            return;
        }

        if (password.length() < 6) {
            statusLabel.setText("Password must be at least 6 characters.");
            return;
        }
        
        int confirm = JOptionPane.showConfirmDialog(this, 
            "Sign up with username '" + username + "'?", 
            "Confirm Signup", JOptionPane.YES_NO_OPTION);
            
        if (confirm == JOptionPane.YES_OPTION) {
            userManager.registerUser(username, password)
                .ifPresentOrElse(
                    userId -> {
                        statusLabel.setText("Sign Up successful. Logged in as " + username + ".");
                        clearFields();
                        mainFrame.showChat(userId);
                    },
                    () -> statusLabel.setText("Sign Up failed. Username already taken.")
                );
        }
    }
    
    private void clearFields() {
        usernameField.setText("");
        passwordField.setText("");
    }
}
