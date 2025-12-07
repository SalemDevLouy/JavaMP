package com.example.cloudmp;

import com.example.cloudmp.service.AuthService;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;

import java.sql.SQLException;

/**
 * RecoverPasswordScreen - JavaFX password recovery form.
 */
public class RecoverPasswordScreen {
    private final Stage stage;
    private final Runnable onBack;
    private final VBox root;
    private final AuthService authService;

    public RecoverPasswordScreen(Stage stage, Runnable onBack) {
        this.stage = stage;
        this.onBack = onBack;
        this.authService = new AuthService();
        this.root = createRecoverForm();
    }

    public VBox getView() {
        return root;
    }

    private VBox createRecoverForm() {
        VBox form = new VBox(20);
        form.setPadding(new Insets(40));
        form.setAlignment(Pos.CENTER);
        form.setStyle("-fx-background-color: #f5f5f5;");

        // Title
        Label titleLabel = new Label("Password Recovery");
        titleLabel.setStyle("-fx-font-size: 26px; -fx-font-weight: bold; -fx-text-fill: #2c3e50;");

        Label infoLabel = new Label("Enter your email address to receive your password.");
        infoLabel.setStyle("-fx-font-size: 13px; -fx-text-fill: #7f8c8d;");
        infoLabel.setWrapText(true);
        infoLabel.setMaxWidth(350);

        // Email field
        Label emailLabel = new Label("Email:");
        emailLabel.setStyle("-fx-font-size: 14px;");
        TextField emailField = new TextField();
        emailField.setPromptText("Enter your email");
        emailField.setPrefWidth(350);
        emailField.setStyle("-fx-font-size: 13px; -fx-padding: 10px;");

        // Message label
        Label messageLabel = new Label();
        messageLabel.setStyle("-fx-font-size: 13px;");
        messageLabel.setWrapText(true);
        messageLabel.setMaxWidth(350);

        // Buttons
        Button recoverBtn = new Button("Send Password");
        recoverBtn.setPrefWidth(170);
        recoverBtn.setPrefHeight(40);
        recoverBtn.setStyle("-fx-background-color: #e67e22; -fx-text-fill: white; -fx-font-size: 14px; -fx-font-weight: bold;");

        Button backBtn = new Button("Back");
        backBtn.setPrefWidth(170);
        backBtn.setPrefHeight(40);
        backBtn.setStyle("-fx-background-color: #95a5a6; -fx-text-fill: white; -fx-font-size: 14px;");

        HBox buttonBox = new HBox(10);
        buttonBox.setAlignment(Pos.CENTER);
        buttonBox.getChildren().addAll(recoverBtn, backBtn);

        // Event handlers
        recoverBtn.setOnAction(e -> {
            String email = emailField.getText().trim();

            if (email.isEmpty()) {
                messageLabel.setStyle("-fx-text-fill: #e74c3c; -fx-font-size: 13px;");
                messageLabel.setText("Please enter your email address.");
                return;
            }

            try {
                boolean sent = authService.recoverPassword(email);
                if (sent) {
                    messageLabel.setStyle("-fx-text-fill: #27ae60; -fx-font-size: 13px;");
                    messageLabel.setText("Password recovery email sent successfully! Check your inbox (or console if using fake email).");
                } else {
                    messageLabel.setStyle("-fx-text-fill: #e74c3c; -fx-font-size: 13px;");
                    messageLabel.setText("Email not found or sending failed.");
                }
                emailField.clear();
            } catch (SQLException ex) {
                messageLabel.setStyle("-fx-text-fill: #e74c3c; -fx-font-size: 13px;");
                messageLabel.setText("Error: " + ex.getMessage());
            }
        });

        backBtn.setOnAction(e -> onBack.run());

        // Enter key support
        emailField.setOnAction(e -> recoverBtn.fire());

        form.getChildren().addAll(
            titleLabel,
            infoLabel,
            emailLabel, emailField,
            messageLabel,
            buttonBox
        );

        return form;
    }
}
