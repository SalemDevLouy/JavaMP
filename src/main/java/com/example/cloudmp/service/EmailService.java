package com.example.cloudmp.service;

import jakarta.mail.Message;
import jakarta.mail.MessagingException;
import jakarta.mail.PasswordAuthentication;
import jakarta.mail.Session;
import jakarta.mail.Transport;
import jakarta.mail.internet.InternetAddress;
import jakarta.mail.internet.MimeMessage;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

/**
 * EmailService - sends emails using SMTP and Jakarta Mail.
 * Configuration read from src/main/resources/config.properties or environment variables (SMTP_HOST, SMTP_PORT, SMTP_USER, SMTP_PASSWORD, FROM_ADDRESS)
 */
public class EmailService implements IEmailService {
    private final Properties props = new Properties();
    private String user;
    private String password;
    private String fromAddress;

    public EmailService() {
        try (InputStream in = EmailService.class.getResourceAsStream("/config.properties")) {
            if (in != null) props.load(in);
        } catch (IOException e) {
            System.err.println("Warning: cannot load config.properties for email: " + e.getMessage());
        }

        // properties with defaults
        props.put("mail.smtp.host", System.getenv().getOrDefault("SMTP_HOST", props.getProperty("smtp.host", "")));
        props.put("mail.smtp.port", System.getenv().getOrDefault("SMTP_PORT", props.getProperty("smtp.port", "587")));
        props.put("mail.smtp.auth", "true");
        props.put("mail.smtp.starttls.enable", "true");

        user = System.getenv().getOrDefault("SMTP_USER", props.getProperty("smtp.user"));
        password = System.getenv().getOrDefault("SMTP_PASSWORD", props.getProperty("smtp.password"));
        fromAddress = System.getenv().getOrDefault("FROM_ADDRESS", props.getProperty("smtp.from", user));
    }

    /**
     * Send a simple text email.
     */
    @Override
    public boolean sendEmail(String to, String subject, String body) {
        if (user == null || password == null || props.getProperty("mail.smtp.host") == null) {
            System.err.println("Email configuration missing. Skipping email to: " + to);
            return false;
        }

        Session session = Session.getInstance(props, new jakarta.mail.Authenticator() {
            @Override
            protected PasswordAuthentication getPasswordAuthentication() {
                return new PasswordAuthentication(user, password);
            }
        });

        try {
            Message message = new MimeMessage(session);
            message.setFrom(new InternetAddress(fromAddress));
            message.setRecipients(Message.RecipientType.TO, InternetAddress.parse(to));
            message.setSubject(subject);
            message.setText(body);
            Transport.send(message);
            return true;
        } catch (MessagingException e) {
            System.err.println("Failed to send email to " + to + ": " + e.getMessage());
            return false;
        }
    }
}
