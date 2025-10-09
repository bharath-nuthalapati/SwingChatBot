package chat.ai.com;

import javax.swing.*;
import java.awt.*;
import java.util.List;

public class ChatPage extends JPanel {
	private static final long serialVersionUID = 1L;
    private final DefaultListModel<ChatMessage> listModel = new DefaultListModel<>();
    private final JList<ChatMessage> chatList = new JList<>(listModel);
    private final JTextField inputField = new JTextField();
    private final JButton sendButton = new JButton("Send");
    private final ChatController controller;
    private final JLabel loginPromptLabel = new JLabel("Welcome! Start chatting below.");

    public ChatPage(ChatController controller) {
        this.controller = controller;
        setLayout(new BorderLayout());
        setupUIComponents();
        setupActionListeners();
    }

    private void setupUIComponents() {
        chatList.setCellRenderer(new ChatBubbleRenderer());
        // Lighter, neutral background for the chat area
        chatList.setBackground(new Color(245, 245, 245)); 
        chatList.setSelectionBackground(new Color(200, 200, 200)); // Custom selection color

        // Setup the status/prompt label
        loginPromptLabel.setHorizontalAlignment(SwingConstants.CENTER);
        loginPromptLabel.setFont(new Font("Arial", Font.ITALIC, 14));
        loginPromptLabel.setBorder(BorderFactory.createEmptyBorder(5, 0, 5, 0));
        
        // Setup the chat scroll pane
        JScrollPane scrollPane = new JScrollPane(chatList);
        scrollPane.setBorder(BorderFactory.createEmptyBorder(10, 10, 0, 10)); 
        
        // Center panel holds the chat area and the status label (North)
        JPanel centerPanel = new JPanel(new BorderLayout());
        centerPanel.add(loginPromptLabel, BorderLayout.NORTH); 
        centerPanel.add(scrollPane, BorderLayout.CENTER);
        add(centerPanel, BorderLayout.CENTER);

        // Setup the input panel (South)
        JPanel inputPanel = new JPanel(new BorderLayout(10, 0)); // 10px gap between field and button
        inputPanel.setBorder(BorderFactory.createEmptyBorder(5, 10, 10, 10)); 
        inputPanel.add(inputField, BorderLayout.CENTER);
        
        // Style the Send button
        sendButton.setBackground(new Color(60, 140, 255)); 
        sendButton.setForeground(Color.WHITE);
        sendButton.setFocusPainted(false);
        sendButton.setPreferredSize(new Dimension(100, 35)); // Fixed button size for neatness
        
        inputPanel.add(sendButton, BorderLayout.EAST);
        add(inputPanel, BorderLayout.SOUTH);
    }
    
    private void setupActionListeners() {
        sendButton.addActionListener(e -> sendMessage());
        inputField.addActionListener(e -> sendMessage());
    }

    private void sendMessage() {
        String message = inputField.getText().trim();
        if (!message.isEmpty()) {
            controller.sendMessage(message);
            inputField.setText("");
        }
    }

    /**
     * Updates the chat list from the model. Called whenever the model changes.
     */
    public void updateChatList(List<ChatMessage> messages) {
        SwingUtilities.invokeLater(() -> {
            listModel.clear();
            if (messages.isEmpty()) {
                listModel.addElement(new ChatMessage("Hello! I'm your local Ollama bot. Ask me anything.", ChatMessage.Sender.BOT));
            } else {
                for (ChatMessage msg : messages) {
                    listModel.addElement(msg);
                }
            }
            scrollToBottom();
        });
    }
    
    /**
     * Controls the state of the input field based on whether a response is pending.
     * Also updates the status label based on the user's login state.
     */
    public void setUIState(boolean enabled) {
        boolean isGuest = controller.isGuestUser();
        
        // Enable/Disable input controls
        inputField.setEnabled(enabled);
        sendButton.setEnabled(enabled);

        // Update the status label
        if (enabled) {
            if (!isGuest) {
                 loginPromptLabel.setText("Chatting as User #" + controller.getUserId() + ". Your history is being saved.");
                 loginPromptLabel.setForeground(new Color(0, 100, 0)); // Dark Green
            } else {
                loginPromptLabel.setText("Chatting as Guest. Log in via 'User' menu to save history permanently.");
                loginPromptLabel.setForeground(new Color(255, 100, 0)); // Orange Warning
            }
            inputField.requestFocusInWindow();
        } else {
            // State is disabled, meaning a response is being processed
             loginPromptLabel.setText("Bot is typing...");
             loginPromptLabel.setForeground(Color.BLUE);
        }
    }

    private void scrollToBottom() {
        int lastIndex = listModel.getSize() - 1;
        if (lastIndex >= 0) {
            // Scrolls to the last element to keep the conversation visible
            chatList.ensureIndexIsVisible(lastIndex);
        }
    }
}
