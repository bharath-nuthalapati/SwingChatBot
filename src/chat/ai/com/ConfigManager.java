package chat.ai.com;

import java.io.InputStream;
import java.util.Properties;

/**
 * ConfigManager
 *
 * Responsible for loading application configuration from config.properties.
 * * Works robustly in classpath environments (like an Eclipse source folder setup).
 */
public class ConfigManager {

    // Properties object to hold all configuration values
    private static final Properties props = new Properties();

    static {
        // Use try-with-resources for safe and automatic closing of the InputStream
        try (InputStream input = getConfigFileStream()) {
            if (input == null) {
                // File not found in classpath
                System.err.println("CRITICAL ERROR: config.properties file not found in classpath!");
                System.err.println("Ensure the 'resources' folder is marked as a source folder in Eclipse and contains config.properties.");
            } else {
                props.load(input);
                System.out.println("ConfigManager: Loaded config.properties successfully.");
            }
        } catch (Exception e) {
            System.err.println("CRITICAL ERROR: Failed to load config.properties!");
            e.printStackTrace();
        }
    }

    /**
     * Attempts to find the config.properties file using a fail-safe strategy.
     * 1. Thread Context ClassLoader (Best for complex environments/App Servers)
     * 2. Class ClassLoader (Standard fallback)
     *
     * @return The InputStream if found, or null otherwise.
     */
    private static InputStream getConfigFileStream() {
        // Step 1: Try Thread Context ClassLoader
        InputStream input = Thread.currentThread().getContextClassLoader()
                .getResourceAsStream("config.properties");

        // Step 2: Fallback to class-relative ClassLoader if not found
        if (input == null) {
            input = ConfigManager.class.getClassLoader().getResourceAsStream("config.properties");
        }
        return input;
    }

    /**
     * Get the value of a property key from config.properties
     *
     * @param key The property key
     * @return The value as String, trimmed of whitespace, or null if not found
     */
    public static String get(String key) {
        String value = props.getProperty(key);
        return value != null ? value.trim() : null;
    }

    /**
     * Check if a property key exists in config.properties
     *
     * @param key The property key
     * @return true if key exists, false otherwise
     */
    public static boolean contains(String key) {
        return props.containsKey(key);
    }
}
