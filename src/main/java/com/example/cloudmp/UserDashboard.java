package com.example.cloudmp;

import com.example.cloudmp.model.User;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;

/**
 * UserDashboard - Simple dashboard for non-admin users.
 */
public class UserDashboard {
    private final Stage stage;
    private final Runnable onLogout;
    private final User currentUser;
    private final VBox root;

    public UserDashboard(Stage stage, Runnable onLogout, User currentUser) {
        this.stage = stage;
        this.onLogout = onLogout;
        this.currentUser = currentUser;
        this.root = createDashboard();
    }

    public VBox getView() {
        return root;
    }

    private VBox createDashboard() {
        VBox dashboard = new VBox(25);
        dashboard.setPadding(new Insets(40));
        dashboard.setAlignment(Pos.CENTER);
        dashboard.setStyle("-fx-background-color: #ecf0f1;");

        // Title
        Label titleLabel = new Label("User Dashboard");
        titleLabel.setStyle("-fx-font-size: 28px; -fx-font-weight: bold; -fx-text-fill: #2c3e50;");

        // Welcome message
        Label welcomeLabel = new Label("Welcome, " + currentUser.getFullName() + "!");
        welcomeLabel.setStyle("-fx-font-size: 18px; -fx-text-fill: #34495e;");

        // User info card
        VBox infoCard = new VBox(10);
        infoCard.setPadding(new Insets(20));
        infoCard.setAlignment(Pos.CENTER_LEFT);
        infoCard.setStyle("-fx-background-color: white; -fx-background-radius: 10; -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.1), 10, 0, 0, 2);");
        infoCard.setMaxWidth(450);

        Label infoTitle = new Label("Your Account Information");
        infoTitle.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #2c3e50;");

        Label emailInfo = new Label("Email: " + currentUser.getEmail());
        emailInfo.setStyle("-fx-font-size: 14px; -fx-text-fill: #7f8c8d;");

        Label roleInfo = new Label("Role: " + currentUser.getRole());
        roleInfo.setStyle("-fx-font-size: 14px; -fx-text-fill: #7f8c8d;");

        Label statusInfo = new Label("Status: " + currentUser.getStatus());
        statusInfo.setStyle("-fx-font-size: 14px; -fx-text-fill: " + 
            ("approved".equalsIgnoreCase(currentUser.getStatus()) ? "#27ae60" : "#e67e22") + ";");

        infoCard.getChildren().addAll(infoTitle, new Separator(), emailInfo, roleInfo, statusInfo);

        // Info message
        Label messageLabel = new Label("This is a placeholder dashboard for role: " + currentUser.getRole() + 
                                        "\nRole-specific features can be implemented here.");
        messageLabel.setStyle("-fx-font-size: 13px; -fx-text-fill: #95a5a6; -fx-text-alignment: center;");
        messageLabel.setWrapText(true);
        messageLabel.setMaxWidth(400);

        // Logout button
        Button logoutBtn = new Button("Logout");
        logoutBtn.setPrefWidth(200);
        logoutBtn.setPrefHeight(40);
        logoutBtn.setStyle("-fx-background-color: #95a5a6; -fx-text-fill: white; -fx-font-size: 14px; -fx-font-weight: bold;");
        logoutBtn.setOnAction(e -> onLogout.run());

        dashboard.getChildren().addAll(titleLabel, welcomeLabel, infoCard, messageLabel, logoutBtn);

        return dashboard;
    }
}
