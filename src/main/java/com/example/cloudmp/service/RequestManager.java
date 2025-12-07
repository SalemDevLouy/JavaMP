package com.example.cloudmp.service;

import com.example.cloudmp.model.User;
import com.example.cloudmp.repo.UserRepository;

import java.sql.SQLException;
import java.util.List;

/**
 * RequestManager - used by Administrateur to approve or reject registration requests.
 */
public class RequestManager {
    private final UserRepository repo;
    private final IEmailService emailService;

    public RequestManager() {
        this.repo = new UserRepository();
        this.emailService = EmailServiceFactory.createEmailService();
    }

    public List<User> listPending() throws SQLException {
        return repo.findPendingRequests();
    }

    public boolean approve(int userId) throws SQLException {
        boolean updated = repo.updateStatus(userId, "approved");
        if (updated) {
            User u = repo.findById(userId);
            if (u != null) {
                String subject = "Registration approved";
                String body = String.format("Hello %s,\n\nYour registration has been approved. You can now login using your email and password.\n\n-- CloudMP", u.getFullName());
                emailService.sendEmail(u.getEmail(), subject, body);
            }
        }
        return updated;
    }

    public boolean reject(int userId, String reason) throws SQLException {
        boolean updated = repo.updateStatus(userId, "rejected");
        if (updated) {
            User u = repo.findById(userId);
            if (u != null) {
                String subject = "Registration rejected";
                String body = String.format("Hello %s,\n\nYour registration has been rejected. Reason: %s\n\n-- CloudMP", u.getFullName(), reason == null ? "Not provided" : reason);
                emailService.sendEmail(u.getEmail(), subject, body);
            }
        }
        return updated;
    }
}
