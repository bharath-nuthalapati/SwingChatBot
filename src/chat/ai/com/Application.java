package chat.ai.com;

import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;

public class Application {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                // Initialize core services
                DatabaseManager dbManager = new DatabaseManager();
                ChatService chatService = new ChatService(dbManager);
                
                // Start the main application frame
                MainFrame mainFrame = new MainFrame(dbManager, chatService);
                mainFrame.setVisible(true);
                
            } catch (RuntimeException e) {
                System.err.println("Application failed to start due to database/config issue.");
                e.printStackTrace();
                // If the database fails, show a critical error message
                JOptionPane.showMessageDialog(null, 
                    "Application initialization failed. Check console for database configuration errors.", 
                    "Critical Error", JOptionPane.ERROR_MESSAGE);
            }
        });
    }
}
