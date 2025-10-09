package chat.ai.com;

public record ChatMessage(String text, Sender sender) {
    public enum Sender {
        USER, BOT
    }
}
