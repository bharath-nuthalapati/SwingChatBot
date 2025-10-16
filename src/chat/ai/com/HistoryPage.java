package chat.ai.com;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.List;

public class HistoryPage extends JPanel {
	private static final long serialVersionUID = 1L;
    private final DatabaseManager dbManager;
    private final JList<String> historyList = new JList<>();
    private final DefaultListModel<String> listModel = new DefaultListModel<>();

    public HistoryPage(DatabaseManager dbManager) {
        this.dbManager = dbManager;
        setLayout(new BorderLayout(10, 10));
        setBorder(new EmptyBorder(10, 10, 10, 10));
        setupUI();
    }

    private void setupUI() {
        historyList.setModel(listModel);
        historyList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        historyList.setFont(new Font("Monospaced", Font.PLAIN, 12));
        
        JScrollPane scrollPane = new JScrollPane(historyList);
        scrollPane.setBorder(BorderFactory.createTitledBorder("Chat History"));
        
        add(scrollPane, BorderLayout.CENTER);
    }

    /**
     * Loads and displays the chat history for the given user ID (or null for guest).
     * @param userId The ID of the logged-in user, or null for guest.
     */
    public void loadHistory(Integer userId) {
        listModel.clear();
        
        // Fetch history for the current user/guest
        List<ChatMessage> history = dbManager.getChatHistory(userId);

        if (userId == null) {
            listModel.addElement("------------------------------------------------------------------");
            listModel.addElement("STATUS: GUEST SESSION");
            // FIX: Corrected message. History IS saved (with NULL ID), but not linked to an account.
            listModel.addElement("Note: This history is saved locally (with NULL user_id). Log in to link history permanently.");
            listModel.addElement("------------------------------------------------------------------");
        } else {
            listModel.addElement("------------------------------------------------------------------");
            listModel.addElement("STATUS: LOGGED IN");
            listModel.addElement("History for User ID: " + userId + " (Saved to Database)");
            listModel.addElement("------------------------------------------------------------------");
        }
        
        // FIX: Removed the restrictive 'if (userId != null)' wrapper. 
        // We display history regardless of user ID, as 'history' already contains the correct data.
        if (history.isEmpty()) {
            String userStatus = (userId != null) ? "User ID " + userId : "this guest session";
            listModel.addElement("\nNo history found for " + userStatus + ".");
        } else {
            for (int i = 0; i < history.size(); i += 2) {
                ChatMessage userMsg = history.get(i);
                // Check if there is a bot response for this user message
                ChatMessage botMsg = (i + 1 < history.size()) ? history.get(i + 1) : null;

                listModel.addElement(">> USER: " + formatTextForDisplay(userMsg.text()));
                
                if (botMsg != null) {
                    listModel.addElement("<< BOT:  " + formatTextForDisplay(botMsg.text()));
                } else {
                    listModel.addElement("<< BOT:  (Awaiting Response/Error)");
                }
                listModel.addElement("------------------------------------------------------------------"); 
            }
        }
    }
    
    private String formatTextForDisplay(String text) {
        // Replace newlines with spaces and truncate long messages
        String singleLine = text.replace('\n', ' ').replaceAll("\\s+", " ").trim();
        int maxLength = 100;
        return singleLine.length() > maxLength ? singleLine.substring(0, maxLength - 3) + "..." : singleLine;
    }
}
