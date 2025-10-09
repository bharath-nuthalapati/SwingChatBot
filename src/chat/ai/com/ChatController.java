package chat.ai.com;

import javax.swing.SwingUtilities;
import java.util.List;

public class ChatController {
    private final ChatModel model;
    private final ChatService chatService;
    private final MainFrame mainFrame; 
    
    private ChatPage view;
    private Integer userId = null; // Current logged-in user ID (null for guest)

    public ChatController(MainFrame mainFrame, ChatModel model, ChatService chatService) {
        this.mainFrame = mainFrame;
        this.model = model;
        this.chatService = chatService;
        
        // The view will be set later by MainFrame after instantiation
    }

    public void setView(ChatPage view) {
        this.view = view;
        this.model.setChangeListener(this.view::updateChatList);
    }
    
    public void setUserId(Integer userId) {
        this.userId = userId;
    }
    
    public Integer getUserId() {
        return this.userId;
    }
    
    // New helper method for UI
    public boolean isGuestUser() {
        return this.userId == null;
    }
    
    public void loadHistory(List<ChatMessage> history) {
        model.loadMessages(history);
    }

    public void sendMessage(String message) {
        // Check if communication is even allowed (always true in this logic, but good practice)
        if (this.view == null) return;

        model.addMessage(new ChatMessage(message, ChatMessage.Sender.USER));
        view.setUIState(false);
        model.addMessage(new ChatMessage("...", ChatMessage.Sender.BOT));

        // Use the current userId when calling the service
        chatService.generateResponseAsync(this.userId, message)
            .thenAccept(botResponse -> SwingUtilities.invokeLater(() -> {
                model.removeLastMessage(); // Remove "typing..."
                model.addMessage(new ChatMessage(botResponse, ChatMessage.Sender.BOT));
                view.setUIState(true);
            }))
            .exceptionally(ex -> {
                SwingUtilities.invokeLater(() -> {
                    model.removeLastMessage();
                    // Display the exception's message in the chat
                    String errorMessage = "Error: " + ex.getMessage();
                    model.addMessage(new ChatMessage(errorMessage, ChatMessage.Sender.BOT));
                    view.setUIState(true);
                });
                return null;
            });
    }
}
