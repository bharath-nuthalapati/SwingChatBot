package chat.ai.com;

import javax.swing.*;
import java.awt.*;
// Removed imports for Observable/Observer
import java.util.List; 
//import java.util.Observer;

// Removed 'implements Observer'
public class ChatbotUI extends JFrame {
	private static final long serialVersionUID = 1L;
    private final DefaultListModel<ChatMessage> listModel = new DefaultListModel<>();
    private final JList<ChatMessage> chatList = new JList<>(listModel);
    private final JTextField inputField = new JTextField();
    private final JButton sendButton = new JButton("Send");
    private final ChatController controller;

    public ChatbotUI(ChatController controller) {
        this.controller = controller;
        setTitle("AI Chatbot");
        setSize(500, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());
        setupUIComponents();
        setupActionListeners();
    }

    private void setupUIComponents() {
        chatList.setCellRenderer(new ChatBubbleRenderer());
        
        // Minor improvement for fixed size components
        inputField.setPreferredSize(new Dimension(300, 30));
        sendButton.setPreferredSize(new Dimension(100, 30));

        add(new JScrollPane(chatList), BorderLayout.CENTER);

        JPanel inputPanel = new JPanel(new BorderLayout());
        inputPanel.add(inputField, BorderLayout.CENTER);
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
     * New update method to replace the deprecated Observer.update()
     * Called by the ChatController upon receiving a model change event.
     * @param messages The complete and updated list of messages from the model.
     */
    public void updateChatList(List<ChatMessage> messages) {
        // Ensure UI updates run on the Event Dispatch Thread (EDT)
        SwingUtilities.invokeLater(() -> {
            listModel.clear();
            for (ChatMessage msg : messages) {
                listModel.addElement(msg);
            }
            scrollToBottom();
        });
    }
    
    public void setUIState(boolean enabled) {
        inputField.setEnabled(enabled);
        sendButton.setEnabled(enabled);
        if (enabled) {
            inputField.requestFocusInWindow();
        }
    }

    private void scrollToBottom() {
        int lastIndex = listModel.getSize() - 1;
        if (lastIndex >= 0) {
            chatList.ensureIndexIsVisible(lastIndex);
        }
    }
}