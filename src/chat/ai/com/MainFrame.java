package chat.ai.com;

import javax.swing.*;
import java.awt.*;
import java.util.List;

public class MainFrame extends JFrame {
	private static final long serialVersionUID = 1L;
    private final CardLayout cardLayout = new CardLayout();
    private final JPanel cardPanel = new JPanel(cardLayout);
    
    private final ChatController chatController;
    private final DatabaseManager dbManager;
    private final UserManager userManager;
    
    // Pages
    private ChatPage chatPage;
    private LoginPage loginPage;
    private HistoryPage historyPage;
    
    // State
    private Integer currentUserId = null; // null means guest
    private String currentUsername = "Guest";
    
    // Menu Bar Components
    private JMenu userMenu;
    private JMenuItem historyItem;
    private JMenuItem loginLogoutItem;

    public MainFrame(DatabaseManager dbManager, ChatService chatService) {
        this.dbManager = dbManager;
        this.userManager = new UserManager(dbManager);
        
        // Initialize model with initial (guest) history
        List<ChatMessage> initialMessages = dbManager.getChatHistory(null);
        ChatModel chatModel = new ChatModel(initialMessages);
        
        // Pass 'this' reference for controller callbacks
        this.chatController = new ChatController(this, chatModel, chatService);

        setTitle("AI Chatbot");
        setSize(800, 650);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        
        setupPages();
        setupMenuBar();
        
        add(cardPanel, BorderLayout.CENTER);
        
        // Start by showing the Login page, as it offers the Guest option.
        showLogin();
    }
    
    private void setupPages() {
        loginPage = new LoginPage(this, userManager);
        chatPage = new ChatPage(chatController);
        historyPage = new HistoryPage(dbManager);
        
        chatController.setView(chatPage); // Inject the view into the controller

        cardPanel.add(loginPage, "Login");
        cardPanel.add(chatPage, "Chat");
        cardPanel.add(historyPage, "History");
    }
    
    private void setupMenuBar() {
        JMenuBar menuBar = new JMenuBar();
        
        JMenu viewMenu = new JMenu("View");
        
        historyItem = new JMenuItem("Show History");
        historyItem.addActionListener(e -> showHistory());
        viewMenu.add(historyItem);
        
        userMenu = new JMenu(); // Will be set by updateUserMenu
        loginLogoutItem = new JMenuItem();
        loginLogoutItem.addActionListener(e -> toggleLoginLogout());
        
        userMenu.add(loginLogoutItem);
        
        menuBar.add(viewMenu);
        menuBar.add(userMenu);
        setJMenuBar(menuBar);
        updateUserMenu();
    }
    
    private void updateUserMenu() {
        if (currentUserId == null) {
            currentUsername = "Guest";
            loginLogoutItem.setText("Login / Sign Up");
            historyItem.setEnabled(true); // Always allow guests to see their (null user_id) history
        } else {
            currentUsername = "User #" + currentUserId;
            loginLogoutItem.setText("Logout (" + currentUsername + ")");
            historyItem.setEnabled(true);
        }
        userMenu.setText("User: " + currentUsername);
        
        // Update the ChatController's user state
        chatController.setUserId(currentUserId);
        
        // Update chat page UI state after potential user change
        if (chatPage != null) {
            chatPage.setUIState(true);
        }
    }
    
    // --- Navigation Methods ---

    public void showLogin() {
        cardLayout.show(cardPanel, "Login");
        setTitle("AI Chatbot - Login Required");
    }
    
    public void showChat(Integer userId) {
        this.currentUserId = userId;
        updateUserMenu();
        
        // Load the correct history for the new user (or guest)
        List<ChatMessage> history = dbManager.getChatHistory(userId);
        chatController.loadHistory(history);
        
        cardLayout.show(cardPanel, "Chat");
        //setTitle("AI Chatbot - Chatting as " + userID);
    }

    public void showHistory() {
        // Load history for the current user (logged-in or guest/null)
        historyPage.loadHistory(currentUserId);
        
        cardLayout.show(cardPanel, "History");
        setTitle("AI Chatbot - History for " + currentUsername);
    }
    
    private void toggleLoginLogout() {
        if (currentUserId != null) {
            // Logout logic
            currentUserId = null;
            JOptionPane.showMessageDialog(this, "Logged out successfully.", "Logout", JOptionPane.INFORMATION_MESSAGE);
            showChat(null); // Switch to Chat in Guest mode
        } else {
            // Switch to Login screen
            showLogin();
        }
    }
}
