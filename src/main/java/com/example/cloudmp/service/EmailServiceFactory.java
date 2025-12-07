package com.example.cloudmp.service;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

/**
 * EmailServiceFactory - Creates appropriate email service based on configuration.
 * Reads 'email.mode' from config.properties:
 *   - 'fake' or 'test' or 'dev' → FakeEmailService (console output only)
 *   - 'real' or 'production' → EmailService (actual SMTP)
 *   - not set or invalid → defaults to FakeEmailService (safe default)
 */
public class EmailServiceFactory {
    
    private static final String CONFIG_FILE = "/config.properties";
    private static Boolean useFakeEmail = null;
    
    /**
     * Create the appropriate email service based on configuration.
     */
    public static IEmailService createEmailService() {
        if (useFakeEmail == null) {
            loadConfig();
        }
        
        if (useFakeEmail) {
            return new FakeEmailService();
        } else {
            return new EmailService();
        }
    }
    
    /**
     * Check if fake email mode is enabled.
     */
    public static boolean isFakeEmailMode() {
        if (useFakeEmail == null) {
            loadConfig();
        }
        return useFakeEmail;
    }
    
    /**
     * Load configuration and determine email mode.
     */
    private static void loadConfig() {
        // Default to fake email (safe for development)
        useFakeEmail = true;
        
        try (InputStream in = EmailServiceFactory.class.getResourceAsStream(CONFIG_FILE)) {
            if (in != null) {
                Properties props = new Properties();
                props.load(in);
                String mode = props.getProperty("email.mode", "fake").toLowerCase().trim();
                
                // Check environment variable override
                String envMode = System.getenv("EMAIL_MODE");
                if (envMode != null && !envMode.isBlank()) {
                    mode = envMode.toLowerCase().trim();
                }
                
                // Determine if we should use real email
                useFakeEmail = !("real".equals(mode) || "production".equals(mode) || "prod".equals(mode));
                
            }
        } catch (IOException e) {
            System.err.println("Warning: Could not load email config, using fake email service: " + e.getMessage());
            useFakeEmail = true;
        }
    }
    
    /**
     * Force fake email mode (useful for testing).
     */
    public static void setFakeEmailMode(boolean fake) {
        useFakeEmail = fake;
    }
}
