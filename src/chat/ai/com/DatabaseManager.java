package chat.ai.com;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class DatabaseManager {

    private final String dbUrl;
    private final String dbUser;
    private final String dbPassword;

    static {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            throw new IllegalStateException("MySQL JDBC driver not found on the module path", e);
        }
    }

    public DatabaseManager() {
        this.dbUrl = ConfigManager.get("db.url");
        this.dbUser = ConfigManager.get("db.user");
        this.dbPassword = ConfigManager.get("db.password");
        initDatabase();
    }

    public Connection createConnection() throws SQLException {
        // If config values are null (because config.properties couldn't be loaded), this will throw SQLException
        return DriverManager.getConnection(dbUrl, dbUser, dbPassword);
    }
    
    private void initDatabase() {
        try {
            ensureDatabaseExists();
            ensureTablesExist();
        } catch (SQLException e) {
            throw new RuntimeException("Failed to initialize database", e);
        }
    }

    private void ensureTablesExist() throws SQLException {
        // Create chats table (Updated to include user_id)
        String chatsSql = """
            CREATE TABLE IF NOT EXISTS chats (
                id INT AUTO_INCREMENT PRIMARY KEY,
                user_id INT, -- Nullable to support guest users
                user_message TEXT NOT NULL,
                bot_response TEXT NOT NULL,
                created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
            )
            """;
        
        // Create users table
        String usersSql = """
            CREATE TABLE IF NOT EXISTS users (
                id INT AUTO_INCREMENT PRIMARY KEY,
                username VARCHAR(255) UNIQUE NOT NULL,
                password_hash VARCHAR(255) NOT NULL,
                created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
            )
            """;

        try (Connection conn = createConnection(); Statement stmt = conn.createStatement()) {
            stmt.executeUpdate(chatsSql);
            stmt.executeUpdate(usersSql);
        }
    }
    
    /**
     * Saves a chat message pair associated with a user ID.
     */
    public void saveChat(Integer userId, String userMessage, String botResponse) {
        String sql = "INSERT INTO chats (user_id, user_message, bot_response) VALUES (?, ?, ?)";
        try (Connection conn = createConnection(); 
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            if (userId == null) {
                pstmt.setNull(1, Types.INTEGER);
            } else {
                pstmt.setInt(1, userId);
            }
            pstmt.setString(2, userMessage);
            pstmt.setString(3, botResponse);
            pstmt.executeUpdate();

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
    
    /**
     * Retrieves all chat messages for a specific user ID, or all guest messages if userId is null.
     */
    public List<ChatMessage> getChatHistory(Integer userId) {
        List<ChatMessage> history = new ArrayList<>();
        
        String finalSql;
        // Guest users have NULL user_id
        if (userId == null) {
            finalSql = "SELECT user_message, bot_response FROM chats WHERE user_id IS NULL ORDER BY created_at ASC";
        } else {
            finalSql = "SELECT user_message, bot_response FROM chats WHERE user_id = ? ORDER BY created_at ASC";
        }

        try (Connection conn = createConnection();
             PreparedStatement pstmt = conn.prepareStatement(finalSql)) {
            
            if (userId != null) {
                 pstmt.setInt(1, userId);
            }

            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    String userMsg = rs.getString("user_message");
                    String botMsg = rs.getString("bot_response");
                    
                    history.add(new ChatMessage(userMsg, ChatMessage.Sender.USER));
                    // Check if botMsg is null or empty before adding a BOT message
                    if (botMsg != null && !botMsg.trim().isEmpty()) {
                        history.add(new ChatMessage(botMsg, ChatMessage.Sender.BOT));
                    }
                }
            }
        } catch (SQLException e) {
            // This is non-critical during runtime, but useful for debugging
            System.err.println("Failed to load chat history: " + e.getMessage());
        }
        return history;
    }
    
    private void ensureDatabaseExists() throws SQLException {
        try (Connection ignored = createConnection()) {
            return;
        } catch (SQLSyntaxErrorException e) {
            if (isUnknownDatabaseError(e)) {
                createDatabase();
            } else {
                throw e;
            }
        }
    }

    private void createDatabase() throws SQLException {
        String databaseName = extractDatabaseName(dbUrl);
        if (databaseName == null || databaseName.isBlank()) {
            throw new SQLException("Unable to determine database name from URL: " + dbUrl);
        }

        String adminUrl = buildAdminUrl(dbUrl, databaseName);
        try (Connection conn = DriverManager.getConnection(adminUrl, dbUser, dbPassword);
             Statement stmt = conn.createStatement()) {
            stmt.executeUpdate("CREATE DATABASE IF NOT EXISTS `" + databaseName + "`");
            System.out.println("Database '" + databaseName + "' created successfully.");
        }
    }

    private boolean isUnknownDatabaseError(SQLException e) {
        String message = e.getMessage();
        return message != null && message.toLowerCase().contains("unknown database");
    }

    private String extractDatabaseName(String url) {
        int slashIndex = url.lastIndexOf('/');
        if (slashIndex == -1 || slashIndex + 1 >= url.length()) {
            return null;
        }
        int queryIndex = url.indexOf('?', slashIndex);
        if (queryIndex == -1) {
            queryIndex = url.length();
        }
        return url.substring(slashIndex + 1, queryIndex);
    }

    private String buildAdminUrl(String url, String databaseName) {
        int slashIndex = url.lastIndexOf('/');
        if (slashIndex == -1) {
            return url;
        }
        int queryIndex = url.indexOf('?', slashIndex);
        if (queryIndex == -1) {
            return url.substring(0, slashIndex + 1);
        }
        return url.substring(0, slashIndex + 1) + url.substring(queryIndex);
    }
}
