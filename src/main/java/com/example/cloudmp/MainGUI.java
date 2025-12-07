package com.example.cloudmp;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;

/**
 * MainGUI - JavaFX GUI entry point for CloudMP application.
 * Provides a graphical interface for login, registration, and password recovery.
 */
public class MainGUI extends Application {

    private Stage primaryStage;
    
    public static void main(String[] args) {
        launch(args);
    }

    @Override
    public void start(Stage primaryStage) {
        this.primaryStage = primaryStage;
        primaryStage.setTitle("CloudMP - User Management System");
        
        showLoginScreen();
        
        primaryStage.show();
    }

    /**
     * Show the main login/welcome screen.
     */
    private void showLoginScreen() {
        VBox root = new VBox(20);
        root.setPadding(new Insets(40));
        root.setAlignment(Pos.CENTER);
        root.setStyle("-fx-background-color: #f5f5f5;");

        // Title
        Label titleLabel = new Label("CloudMP");
        titleLabel.setStyle("-fx-font-size: 32px; -fx-font-weight: bold; -fx-text-fill: #2c3e50;");

        Label subtitleLabel = new Label("User Management System");
        subtitleLabel.setStyle("-fx-font-size: 16px; -fx-text-fill: #7f8c8d;");

        // Buttons
        Button loginBtn = createStyledButton("Login", "#3498db");
        loginBtn.setOnAction(e -> showLoginForm());

        Button registerBtn = createStyledButton("Register", "#2ecc71");
        registerBtn.setOnAction(e -> showRegisterForm());

        Button recoverBtn = createStyledButton("Recover Password", "#e67e22");
        recoverBtn.setOnAction(e -> showRecoverPasswordForm());

        Button exitBtn = createStyledButton("Exit", "#95a5a6");
        exitBtn.setOnAction(e -> primaryStage.close());

        VBox buttonBox = new VBox(15);
        buttonBox.setAlignment(Pos.CENTER);
        buttonBox.getChildren().addAll(loginBtn, registerBtn, recoverBtn, exitBtn);

        root.getChildren().addAll(titleLabel, subtitleLabel, new Label(), buttonBox);

        Scene scene = new Scene(root, 600, 500);
        primaryStage.setScene(scene);
    }

    /**
     * Show login form.
     */
    private void showLoginForm() {
        LoginScreen loginScreen = new LoginScreen(primaryStage, this::showLoginScreen);
        Scene scene = new Scene(loginScreen.getView(), 600, 500);
        primaryStage.setScene(scene);
    }

    /**
     * Show registration form.
     */
    private void showRegisterForm() {
        RegisterScreen registerScreen = new RegisterScreen(primaryStage, this::showLoginScreen);
        Scene scene = new Scene(registerScreen.getView(), 600, 600);
        primaryStage.setScene(scene);
    }

    /**
     * Show password recovery form.
     */
    private void showRecoverPasswordForm() {
        RecoverPasswordScreen recoverScreen = new RecoverPasswordScreen(primaryStage, this::showLoginScreen);
        Scene scene = new Scene(recoverScreen.getView(), 600, 400);
        primaryStage.setScene(scene);
    }

    /**
     * Create a styled button.
     */
    private Button createStyledButton(String text, String color) {
        Button button = new Button(text);
        button.setPrefWidth(250);
        button.setPrefHeight(45);
        button.setStyle(
            "-fx-background-color: " + color + "; " +
            "-fx-text-fill: white; " +
            "-fx-font-size: 14px; " +
            "-fx-font-weight: bold; " +
            "-fx-background-radius: 5; " +
            "-fx-cursor: hand;"
        );
        
        button.setOnMouseEntered(e -> button.setOpacity(0.8));
        button.setOnMouseExited(e -> button.setOpacity(1.0));
        
        return button;
    }
}
