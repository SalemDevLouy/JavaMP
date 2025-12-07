package com.example.cloudmp;

import com.example.cloudmp.model.User;
import com.example.cloudmp.service.AuthService;
import com.example.cloudmp.service.RequestManager;

import java.sql.SQLException;
import java.util.List;
import java.util.Scanner;

/**
 * Main - console UI providing registration, login and admin review.
 */
public class Main {
    private static final Scanner scanner = new Scanner(System.in);
    private final AuthService authService = new AuthService();
    private final RequestManager requestManager = new RequestManager();

    public static void main(String[] args) {
        new Main().run();
    }

    private void run() {
        while (true) {
            showMainMenu();
            String choice = scanner.nextLine().trim();
            try {
                switch (choice) {
                    case "1" -> doRegister();
                    case "2" -> doLogin();
                    case "3" -> doRecover();
                    case "0" -> {
                        System.out.println("Goodbye");
                        return;
                    }
                    default -> System.out.println("Unknown option");
                }
            } catch (SQLException e) {
                System.err.println("Database error: " + e.getMessage());
            }
        }
    }

    private void showMainMenu() {
        System.out.println("\n=== CloudMP ===");
        System.out.println("1) Register");
        System.out.println("2) Login");
        System.out.println("3) Recover Password");
        System.out.println("0) Exit");
        System.out.print("Choose: ");
    }

    private void doRegister() throws SQLException {
        System.out.println("-- Registration --");
        System.out.print("Full name: ");
        String fullName = scanner.nextLine().trim();
        System.out.print("Email: ");
        String email = scanner.nextLine().trim();
        System.out.print("Password: ");
        String password = scanner.nextLine().trim();
        System.out.println("Roles: Administrateur, Gestionnaire, Travailleur, Enseignant, Etudiant");
        System.out.print("Role: ");
        String role = scanner.nextLine().trim();

        User u = new User();
        u.setFullName(fullName);
        u.setEmail(email);
        u.setPassword(password);
        u.setRole(role);
        u.setStatus("pending");

        User saved = authService.register(u);
        System.out.println("Registered (pending approval). ID=" + saved.getId());
    }

    private void doLogin() throws SQLException {
        System.out.println("-- Login --");
        System.out.print("Email: ");
        String email = scanner.nextLine().trim();
        System.out.print("Password: ");
        String password = scanner.nextLine().trim();

        User u = authService.login(email, password);
        if (u == null) {
            System.out.println("Login failed: check email/password or account not approved.");
            return;
        }

        System.out.println("Welcome, " + u.getFullName() + " (" + u.getRole() + ")");
        switch (u.getRole()) {
            case "Administrateur" -> adminDashboard();
            default -> simpleDashboard(u);
        }
    }

    private void doRecover() throws SQLException {
        System.out.println("-- Password Recovery --");
        System.out.print("Email: ");
        String email = scanner.nextLine().trim();
        boolean ok = authService.recoverPassword(email);
        if (ok) System.out.println("If the email exists, the password was sent.");
        else System.out.println("No such user or email sending failed.");
    }

    private void adminDashboard() throws SQLException {
        while (true) {
            System.out.println("\n--- Admin Dashboard ---");
            System.out.println("1) List pending requests");
            System.out.println("2) Approve request");
            System.out.println("3) Reject request");
            System.out.println("0) Logout");
            System.out.print("Choose: ");
            String c = scanner.nextLine().trim();
            switch (c) {
                case "1" -> listPending();
                case "2" -> approve();
                case "3" -> reject();
                case "0" -> { return; }
                default -> System.out.println("Unknown option");
            }
        }
    }

    private void listPending() throws SQLException {
        List<User> pending = requestManager.listPending();
        System.out.println("Pending requests:");
        for (User u : pending) System.out.println(u.getId() + ": " + u.getFullName() + " <" + u.getEmail() + "> role=" + u.getRole());
    }

    private void approve() throws SQLException {
        System.out.print("Enter user ID to approve: ");
        String idStr = scanner.nextLine().trim();
        int id = Integer.parseInt(idStr);
        boolean ok = requestManager.approve(id);
        System.out.println(ok ? "Approved" : "Failed to approve");
    }

    private void reject() throws SQLException {
        System.out.print("Enter user ID to reject: ");
        String idStr = scanner.nextLine().trim();
        int id = Integer.parseInt(idStr);
        System.out.print("Reason: ");
        String reason = scanner.nextLine().trim();
        boolean ok = requestManager.reject(id, reason);
        System.out.println(ok ? "Rejected" : "Failed to reject");
    }

    private void simpleDashboard(User u) {
        System.out.println("-- Dashboard for role: " + u.getRole() + " --");
        System.out.println("(This is a placeholder. Implement role-specific features as needed.)");
    }
}
