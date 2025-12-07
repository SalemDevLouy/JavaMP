package com.example.cloudmp;

import com.example.cloudmp.model.User;
import com.example.cloudmp.service.AuthService;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;

import java.sql.SQLException;

/**
 * LoginScreen - JavaFX login form.
 */
public class LoginScreen {
    private final Stage stage;
    private final Runnable onBack;
    private final VBox root;
    private final AuthService authService;

    public LoginScreen(Stage stage, Runnable onBack) {
        this.stage = stage;
        this.onBack = onBack;
        this.authService = new AuthService();
        this.root = createLoginForm();
    }

    public VBox getView() {
        return root;
    }

    private VBox createLoginForm() {
        VBox form = new VBox(20);
        form.setPadding(new Insets(40));
        form.setAlignment(Pos.CENTER);
        form.setStyle("-fx-background-color: #f5f5f5;");

        // Title
        Label titleLabel = new Label("Login");
        titleLabel.setStyle("-fx-font-size: 28px; -fx-font-weight: bold; -fx-text-fill: #2c3e50;");

        // Email field
        Label emailLabel = new Label("Email:");
        emailLabel.setStyle("-fx-font-size: 14px;");
        TextField emailField = new TextField();
        emailField.setPromptText("Enter your email");
        emailField.setPrefWidth(350);
        emailField.setStyle("-fx-font-size: 13px; -fx-padding: 10px;");

        // Password field
        Label passwordLabel = new Label("Password:");
        passwordLabel.setStyle("-fx-font-size: 14px;");
        PasswordField passwordField = new PasswordField();
        passwordField.setPromptText("Enter your password");
        passwordField.setPrefWidth(350);
        passwordField.setStyle("-fx-font-size: 13px; -fx-padding: 10px;");

        // Message label
        Label messageLabel = new Label();
        messageLabel.setStyle("-fx-font-size: 13px;");
        messageLabel.setWrapText(true);
        messageLabel.setMaxWidth(350);

        // Buttons
        Button loginBtn = new Button("Login");
        loginBtn.setPrefWidth(170);
        loginBtn.setPrefHeight(40);
        loginBtn.setStyle("-fx-background-color: #3498db; -fx-text-fill: white; -fx-font-size: 14px; -fx-font-weight: bold;");

        Button backBtn = new Button("Back");
        backBtn.setPrefWidth(170);
        backBtn.setPrefHeight(40);
        backBtn.setStyle("-fx-background-color: #95a5a6; -fx-text-fill: white; -fx-font-size: 14px;");

        HBox buttonBox = new HBox(10);
        buttonBox.setAlignment(Pos.CENTER);
        buttonBox.getChildren().addAll(loginBtn, backBtn);

        // Event handlers
        loginBtn.setOnAction(e -> {
            String email = emailField.getText().trim();
            String password = passwordField.getText().trim();

            if (email.isEmpty() || password.isEmpty()) {
                messageLabel.setStyle("-fx-text-fill: #e74c3c; -fx-font-size: 13px;");
                messageLabel.setText("Please fill in all fields.");
                return;
            }

            try {
                User user = authService.login(email, password);
                if (user == null) {
                    messageLabel.setStyle("-fx-text-fill: #e74c3c; -fx-font-size: 13px;");
                    messageLabel.setText("Login failed. Check your email/password or account status.");
                } else {
                    messageLabel.setStyle("-fx-text-fill: #27ae60; -fx-font-size: 13px;");
                    messageLabel.setText("Welcome, " + user.getFullName() + "!");
                    
                    // Show dashboard based on role
                    if ("Administrateur".equals(user.getRole())) {
                        showAdminDashboard(user);
                    } else {
                        showUserDashboard(user);
                    }
                }
            } catch (SQLException ex) {
                messageLabel.setStyle("-fx-text-fill: #e74c3c; -fx-font-size: 13px;");
                messageLabel.setText("Database error: " + ex.getMessage());
            }
        });

        backBtn.setOnAction(e -> onBack.run());

        // Enter key support
        passwordField.setOnAction(e -> loginBtn.fire());

        form.getChildren().addAll(
            titleLabel,
            emailLabel, emailField,
            passwordLabel, passwordField,
            messageLabel,
            buttonBox
        );

        return form;
    }

    private void showAdminDashboard(User user) {
        AdminDashboard dashboard = new AdminDashboard(stage, onBack, user);
        Scene scene = new Scene(dashboard.getView(), 800, 600);
        stage.setScene(scene);
    }

    private void showUserDashboard(User user) {
        // Route to appropriate dashboard based on role
        switch (user.getRole()) {
            case "Etudiant":
                StudentDashboard studentDashboard = new StudentDashboard(stage, onBack, user);
                Scene studentScene = new Scene(studentDashboard.getView(), 1000, 700);
                stage.setScene(studentScene);
                break;
            case "Enseignant":
                TeacherDashboard teacherDashboard = new TeacherDashboard(stage, onBack, user);
                Scene teacherScene = new Scene(teacherDashboard.getView(), 1000, 700);
                stage.setScene(teacherScene);
                break;
            case "Gestionnaire":
                ManagerDashboard managerDashboard = new ManagerDashboard(stage, onBack, user);
                Scene managerScene = new Scene(managerDashboard.getView(), 1000, 750);
                stage.setScene(managerScene);
                break;
            case "Travailleur":
                WorkerDashboard workerDashboard = new WorkerDashboard(stage, onBack, user);
                Scene workerScene = new Scene(workerDashboard.getView(), 900, 650);
                stage.setScene(workerScene);
                break;
            default:
                // Fallback for unknown roles
                UserDashboard dashboard = new UserDashboard(stage, onBack, user);
                Scene scene = new Scene(dashboard.getView(), 700, 500);
                stage.setScene(scene);
        }
    }
}
