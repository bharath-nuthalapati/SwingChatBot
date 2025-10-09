package chat.ai.com;

import org.json.JSONArray;
import org.json.JSONObject;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.concurrent.CompletableFuture;

public class ChatService {

    private final DatabaseManager dbManager;
    private final HttpClient httpClient;

    public ChatService(DatabaseManager dbManager) {
        this.dbManager = dbManager;
        this.httpClient = HttpClient.newHttpClient();
    }

    /**
     * Generates a response and handles saving the interaction.
     */
    public CompletableFuture<String> generateResponseAsync(Integer userId, String userMessage) {
        return CompletableFuture.supplyAsync(() -> {
            String botResponse = null;
            try {
                botResponse = callOllama(userMessage);
                if (dbManager != null) {
                    dbManager.saveChat(userId, userMessage, botResponse);
                }
                return botResponse;
            } catch (Exception e) {
                // Log the exception and return the specific error message
                System.err.println("Ollama service error: " + e.getMessage());
                // When an error occurs, save the user message, but the bot response is the error message
                if (dbManager != null) {
                    dbManager.saveChat(userId, userMessage, "Error: " + e.getMessage());
                }
                return "Error: " + e.getMessage();
            }
        });
    }

    private String callOllama(String prompt) throws Exception {
        String apiUrl = ConfigManager.get("ollama.url");
        if (apiUrl == null || (apiUrl = apiUrl.trim()).isBlank()) {
            apiUrl = "http://localhost:11434/api/chat";
        }

        String model = ConfigManager.get("ollama.model");
        if (model == null || (model = model.trim()).isBlank()) {
            throw new IllegalStateException("Missing Ollama model. Set ollama.model in config.properties.");
        }

        JSONObject payload = new JSONObject();
        payload.put("model", model);
        payload.put("stream", false);

        JSONArray messages = new JSONArray();
        JSONObject userMessage = new JSONObject();
        userMessage.put("role", "user");
        userMessage.put("content", prompt);
        messages.put(userMessage);
        payload.put("messages", messages);

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(apiUrl))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(payload.toString()))
                .build();

        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
        if (response.statusCode() != 200) {
            throw new RuntimeException("Ollama call failed with status: " + response.statusCode() + " body: " + response.body());
        }

        JSONObject jsonResponse = new JSONObject(response.body());
        
        // 1. Try to parse the response format for "chat" (message.content)
        if (jsonResponse.has("message")) {
            JSONObject message = jsonResponse.getJSONObject("message");
            if (message.has("content")) {
                return message.getString("content").trim();
            }
        }
        
        // 2. Fallback to "generate" format (plain "response")
        if (jsonResponse.has("response")) {
            return jsonResponse.getString("response").trim();
        }

        throw new RuntimeException("Unexpected Ollama response: " + response.body());
    }
}
