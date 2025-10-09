package chat.ai.com;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Optional;

// NOTE: In a real-world application, passwords MUST be salted and securely hashed (e.g., using BCrypt).
// This class uses plain text for simplicity/demonstration purposes only.
public class UserManager {

    private final DatabaseManager dbManager;

    public UserManager(DatabaseManager dbManager) {
        this.dbManager = dbManager;
    }

    /**
     * Registers a new user.
     */
    public Optional<Integer> registerUser(String username, String password) {
        String insertSql = "INSERT INTO users (username, password_hash) VALUES (?, ?)";
        try (Connection conn = dbManager.createConnection();
             PreparedStatement pstmt = conn.prepareStatement(insertSql, PreparedStatement.RETURN_GENERATED_KEYS)) {

            pstmt.setString(1, username);
            pstmt.setString(2, password); 

            int affectedRows = pstmt.executeUpdate();
            if (affectedRows > 0) {
                try (ResultSet rs = pstmt.getGeneratedKeys()) {
                    if (rs.next()) {
                        return Optional.of(rs.getInt(1));
                    }
                }
            }
        } catch (SQLException e) {
            // MySQL Error code 1062 is for duplicate entry 
            if (e.getErrorCode() == 1062) {
                return Optional.empty();
            }
            e.printStackTrace();
        }
        return Optional.empty();
    }

    /**
     * Authenticates a user.
     */
    public Optional<Integer> loginUser(String username, String password) {
        String selectSql = "SELECT id, password_hash FROM users WHERE username = ?";
        try (Connection conn = dbManager.createConnection();
             PreparedStatement pstmt = conn.prepareStatement(selectSql)) {

            pstmt.setString(1, username);

            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    String storedPasswordHash = rs.getString("password_hash");
                    // Note: Should compare hashed passwords in a real app
                    if (password.equals(storedPasswordHash)) {
                        return Optional.of(rs.getInt("id"));
                    }
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return Optional.empty();
    }
}
