package com.example.cloudmp.service;

/**
 * FakeEmailService - Mock email sender for development and testing.
 * Does NOT send real emails. Instead, prints email details to console.
 */
public class FakeEmailService implements IEmailService {

    public FakeEmailService() {
        System.out.println("━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━");
        System.out.println("📧 FAKE EMAIL SERVICE ACTIVE - No real emails will be sent");
        System.out.println("━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━");
    }

    /**
     * Simulate sending an email by printing to console.
     * Always returns true (successful).
     */
    @Override
    public boolean sendEmail(String to, String subject, String body) {
        System.out.println("\n╔════════════════════════════════════════════════════╗");
        System.out.println("║  📧 FAKE EMAIL SENT (Console Output Only)        ║");
        System.out.println("╚════════════════════════════════════════════════════╝");
        System.out.println("To:      " + to);
        System.out.println("Subject: " + subject);
        System.out.println("─────────────────────────────────────────────────────");
        System.out.println("Body:");
        System.out.println(body);
        System.out.println("─────────────────────────────────────────────────────");
        System.out.println("✅ Fake email delivered successfully (simulated)\n");
        return true;
    }
}
