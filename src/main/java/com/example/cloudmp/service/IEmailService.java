package com.example.cloudmp.service;

/**
 * IEmailService - Interface for email sending implementations.
 * Allows switching between real SMTP and fake/test implementations.
 */
public interface IEmailService {
    /**
     * Send an email.
     * @param to recipient email address
     * @param subject email subject
     * @param body email body/content
     * @return true if sent successfully, false otherwise
     */
    boolean sendEmail(String to, String subject, String body);
}
