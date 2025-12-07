package com.example.cloudmp;

import com.example.cloudmp.model.User;
import com.example.cloudmp.service.AuthService;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;

import java.sql.SQLException;

/**
 * RegisterScreen - JavaFX registration form.
 */
public class RegisterScreen {
    private final Stage stage;
    private final Runnable onBack;
    private final VBox root;
    private final AuthService authService;

    public RegisterScreen(Stage stage, Runnable onBack) {
        this.stage = stage;
        this.onBack = onBack;
        this.authService = new AuthService();
        this.root = createRegisterForm();
    }

    public VBox getView() {
        return root;
    }

    private VBox createRegisterForm() {
        VBox form = new VBox(15);
        form.setPadding(new Insets(30));
        form.setAlignment(Pos.CENTER);
        form.setStyle("-fx-background-color: #f5f5f5;");

        // Title
        Label titleLabel = new Label("Register New Account");
        titleLabel.setStyle("-fx-font-size: 24px; -fx-font-weight: bold; -fx-text-fill: #2c3e50;");

        // Full Name field
        Label nameLabel = new Label("Full Name:");
        nameLabel.setStyle("-fx-font-size: 13px;");
        TextField nameField = new TextField();
        nameField.setPromptText("Enter your full name");
        nameField.setPrefWidth(350);
        nameField.setStyle("-fx-font-size: 13px; -fx-padding: 8px;");

        // Email field
        Label emailLabel = new Label("Email:");
        emailLabel.setStyle("-fx-font-size: 13px;");
        TextField emailField = new TextField();
        emailField.setPromptText("Enter your email");
        emailField.setPrefWidth(350);
        emailField.setStyle("-fx-font-size: 13px; -fx-padding: 8px;");

        // Password field
        Label passwordLabel = new Label("Password:");
        passwordLabel.setStyle("-fx-font-size: 13px;");
        PasswordField passwordField = new PasswordField();
        passwordField.setPromptText("Enter your password");
        passwordField.setPrefWidth(350);
        passwordField.setStyle("-fx-font-size: 13px; -fx-padding: 8px;");

        // Role selection
        Label roleLabel = new Label("Role:");
        roleLabel.setStyle("-fx-font-size: 13px;");
        ComboBox<String> roleCombo = new ComboBox<>();
        roleCombo.getItems().addAll(
            "Administrateur",
            "Gestionnaire",
            "Travailleur",
            "Enseignant",
            "Etudiant"
        );
        roleCombo.setValue("Etudiant");
        roleCombo.setPrefWidth(350);
        roleCombo.setStyle("-fx-font-size: 13px;");

        // Message label
        Label messageLabel = new Label();
        messageLabel.setStyle("-fx-font-size: 12px;");
        messageLabel.setWrapText(true);
        messageLabel.setMaxWidth(350);

        // Buttons
        Button registerBtn = new Button("Register");
        registerBtn.setPrefWidth(170);
        registerBtn.setPrefHeight(35);
        registerBtn.setStyle("-fx-background-color: #2ecc71; -fx-text-fill: white; -fx-font-size: 14px; -fx-font-weight: bold;");

        Button backBtn = new Button("Back");
        backBtn.setPrefWidth(170);
        backBtn.setPrefHeight(35);
        backBtn.setStyle("-fx-background-color: #95a5a6; -fx-text-fill: white; -fx-font-size: 14px;");

        HBox buttonBox = new HBox(10);
        buttonBox.setAlignment(Pos.CENTER);
        buttonBox.getChildren().addAll(registerBtn, backBtn);

        // Event handlers
        registerBtn.setOnAction(e -> {
            String fullName = nameField.getText().trim();
            String email = emailField.getText().trim();
            String password = passwordField.getText().trim();
            String role = roleCombo.getValue();

            if (fullName.isEmpty() || email.isEmpty() || password.isEmpty()) {
                messageLabel.setStyle("-fx-text-fill: #e74c3c; -fx-font-size: 12px;");
                messageLabel.setText("Please fill in all fields.");
                return;
            }

            try {
                User user = new User();
                user.setFullName(fullName);
                user.setEmail(email);
                user.setPassword(password);
                user.setRole(role);
                user.setStatus("pending");

                User saved = authService.register(user);
                messageLabel.setStyle("-fx-text-fill: #27ae60; -fx-font-size: 12px;");
                messageLabel.setText("Registration successful! Your account is pending approval. ID: " + saved.getId());
                
                // Clear fields
                nameField.clear();
                emailField.clear();
                passwordField.clear();
                roleCombo.setValue("Etudiant");
            } catch (SQLException ex) {
                messageLabel.setStyle("-fx-text-fill: #e74c3c; -fx-font-size: 12px;");
                messageLabel.setText("Registration failed: " + ex.getMessage());
            }
        });

        backBtn.setOnAction(e -> onBack.run());

        form.getChildren().addAll(
            titleLabel,
            nameLabel, nameField,
            emailLabel, emailField,
            passwordLabel, passwordField,
            roleLabel, roleCombo,
            messageLabel,
            buttonBox
        );

        return form;
    }
}
