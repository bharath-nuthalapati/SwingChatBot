package chat.ai.com;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

public class ChatModel {
    private List<ChatMessage> messages = new ArrayList<>();
    private Consumer<List<ChatMessage>> changeListener;

    public ChatModel(List<ChatMessage> initialMessages) {
        if (initialMessages != null) {
            this.messages = new ArrayList<>(initialMessages);
        }
    }

    public void setChangeListener(Consumer<List<ChatMessage>> listener) {
        this.changeListener = listener;
    }
    
    /**
     * Replaces the entire message list, used for loading history after login/logout.
     */
    public void loadMessages(List<ChatMessage> newMessages) {
        this.messages = (newMessages != null) ? new ArrayList<>(newMessages) : new ArrayList<>();
        notifyChange();
    }

    public List<ChatMessage> getMessages() {
        return messages;
    }

    public void addMessage(ChatMessage message) {
        messages.add(message);
        notifyChange();
    }

    public void removeLastMessage() {
        if (!messages.isEmpty()) {
            messages.remove(messages.size() - 1);
            notifyChange();
        }
    }

    private void notifyChange() {
        if (changeListener != null) {
            // Pass the entire message list to the listener (the view)
            changeListener.accept(this.messages);
        }
    }
}
