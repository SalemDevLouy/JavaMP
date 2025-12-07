package com.example.cloudmp.service;

import com.example.cloudmp.model.User;
import com.example.cloudmp.repo.UserRepository;

import java.sql.SQLException;

/**
 * AuthService - handles registration, login and password recovery.
 */
public class AuthService {
    private final UserRepository repo;
    private final IEmailService emailService;

    public AuthService() {
        this.repo = new UserRepository();
        this.emailService = EmailServiceFactory.createEmailService();
    }

    /**
     * Register a user. New users get status 'pending'.
     */
    public User register(User user) throws SQLException {
        if (user.getStatus() == null) user.setStatus("pending");
        return repo.save(user);
    }

    /**
     * Basic authentication by email and password. Only approved users allowed.
     */
    public User login(String email, String password) throws SQLException {
        User u = repo.findByEmail(email);
        if (u == null) return null;
        if (!u.getPassword().equals(password)) return null;
        if (!"approved".equalsIgnoreCase(u.getStatus())) return null; // only approved accounts can login
        return u;
    }

    /**
     * Send password to user's email. (Spec requires sending password back.)
     */
    public boolean recoverPassword(String email) throws SQLException {
        User u = repo.findByEmail(email);
        if (u == null) return false;
        String subject = "Password recovery";
        String body = String.format("Hello %s,\n\nYour password is: %s\n\n-- CloudMP", u.getFullName(), u.getPassword());
        return emailService.sendEmail(u.getEmail(), subject, body);
    }
}
