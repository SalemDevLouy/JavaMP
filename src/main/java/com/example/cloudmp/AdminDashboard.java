package com.example.cloudmp;

import com.example.cloudmp.model.User;
import com.example.cloudmp.service.RequestManager;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;
import javafx.stage.Stage;

import java.sql.SQLException;
import java.util.List;

/**
 * AdminDashboard - Admin interface for managing registration requests.
 */
public class AdminDashboard {
    private final Stage stage;
    private final Runnable onLogout;
    private final User currentUser;
    private final VBox root;
    private final RequestManager requestManager;
    private TableView<User> requestTable;
    private Label messageLabel;

    public AdminDashboard(Stage stage, Runnable onLogout, User currentUser) {
        this.stage = stage;
        this.onLogout = onLogout;
        this.currentUser = currentUser;
        this.requestManager = new RequestManager();
        this.root = createDashboard();
    }

    public VBox getView() {
        return root;
    }

    private VBox createDashboard() {
        VBox dashboard = new VBox(15);
        dashboard.setPadding(new Insets(20));
        dashboard.setStyle("-fx-background-color: #ecf0f1;");

        // Header
        HBox header = new HBox();
        header.setAlignment(Pos.CENTER_LEFT);
        header.setSpacing(20);
        
        Label titleLabel = new Label("Admin Dashboard");
        titleLabel.setStyle("-fx-font-size: 24px; -fx-font-weight: bold; -fx-text-fill: #2c3e50;");
        
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        
        Label userLabel = new Label("Welcome, " + currentUser.getFullName());
        userLabel.setStyle("-fx-font-size: 14px; -fx-text-fill: #7f8c8d;");
        
        Button logoutBtn = new Button("Logout");
        logoutBtn.setStyle("-fx-background-color: #95a5a6; -fx-text-fill: white; -fx-font-size: 12px;");
        logoutBtn.setOnAction(e -> onLogout.run());
        
        header.getChildren().addAll(titleLabel, spacer, userLabel, logoutBtn);

        // Message label
        messageLabel = new Label();
        messageLabel.setStyle("-fx-font-size: 13px;");
        messageLabel.setWrapText(true);

        // Table
        requestTable = createRequestTable();
        
        // Buttons
        HBox buttonBox = new HBox(10);
        buttonBox.setAlignment(Pos.CENTER);
        
        Button refreshBtn = new Button("Refresh List");
        refreshBtn.setStyle("-fx-background-color: #3498db; -fx-text-fill: white; -fx-font-size: 13px; -fx-padding: 10px 20px;");
        refreshBtn.setOnAction(e -> loadPendingRequests());
        
        Button approveBtn = new Button("Approve Selected");
        approveBtn.setStyle("-fx-background-color: #27ae60; -fx-text-fill: white; -fx-font-size: 13px; -fx-padding: 10px 20px;");
        approveBtn.setOnAction(e -> approveSelected());
        
        Button rejectBtn = new Button("Reject Selected");
        rejectBtn.setStyle("-fx-background-color: #e74c3c; -fx-text-fill: white; -fx-font-size: 13px; -fx-padding: 10px 20px;");
        rejectBtn.setOnAction(e -> rejectSelected());
        
        buttonBox.getChildren().addAll(refreshBtn, approveBtn, rejectBtn);

        dashboard.getChildren().addAll(header, new Separator(), messageLabel, requestTable, buttonBox);
        
        // Load initial data
        loadPendingRequests();
        
        return dashboard;
    }

    private TableView<User> createRequestTable() {
        TableView<User> table = new TableView<>();
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        table.setPrefHeight(350);

        TableColumn<User, Integer> idCol = new TableColumn<>("ID");
        idCol.setCellValueFactory(new PropertyValueFactory<>("id"));
        idCol.setPrefWidth(50);

        TableColumn<User, String> nameCol = new TableColumn<>("Full Name");
        nameCol.setCellValueFactory(new PropertyValueFactory<>("fullName"));
        nameCol.setPrefWidth(150);

        TableColumn<User, String> emailCol = new TableColumn<>("Email");
        emailCol.setCellValueFactory(new PropertyValueFactory<>("email"));
        emailCol.setPrefWidth(200);

        TableColumn<User, String> roleCol = new TableColumn<>("Role");
        roleCol.setCellValueFactory(new PropertyValueFactory<>("role"));
        roleCol.setPrefWidth(120);

        TableColumn<User, String> statusCol = new TableColumn<>("Status");
        statusCol.setCellValueFactory(new PropertyValueFactory<>("status"));
        statusCol.setPrefWidth(80);

        table.getColumns().addAll(idCol, nameCol, emailCol, roleCol, statusCol);

        return table;
    }

    private void loadPendingRequests() {
        try {
            List<User> pending = requestManager.listPending();
            ObservableList<User> data = FXCollections.observableArrayList(pending);
            requestTable.setItems(data);
            
            messageLabel.setStyle("-fx-text-fill: #3498db; -fx-font-size: 13px;");
            messageLabel.setText("Loaded " + pending.size() + " pending request(s).");
        } catch (SQLException ex) {
            messageLabel.setStyle("-fx-text-fill: #e74c3c; -fx-font-size: 13px;");
            messageLabel.setText("Error loading requests: " + ex.getMessage());
        }
    }

    private void approveSelected() {
        User selected = requestTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            messageLabel.setStyle("-fx-text-fill: #e67e22; -fx-font-size: 13px;");
            messageLabel.setText("Please select a request to approve.");
            return;
        }

        try {
            boolean success = requestManager.approve(selected.getId());
            if (success) {
                messageLabel.setStyle("-fx-text-fill: #27ae60; -fx-font-size: 13px;");
                messageLabel.setText("Approved: " + selected.getFullName() + " (email sent)");
                loadPendingRequests();
            } else {
                messageLabel.setStyle("-fx-text-fill: #e74c3c; -fx-font-size: 13px;");
                messageLabel.setText("Failed to approve request.");
            }
        } catch (SQLException ex) {
            messageLabel.setStyle("-fx-text-fill: #e74c3c; -fx-font-size: 13px;");
            messageLabel.setText("Error: " + ex.getMessage());
        }
    }

    private void rejectSelected() {
        User selected = requestTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            messageLabel.setStyle("-fx-text-fill: #e67e22; -fx-font-size: 13px;");
            messageLabel.setText("Please select a request to reject.");
            return;
        }

        // Show dialog for rejection reason
        TextInputDialog dialog = new TextInputDialog();
        dialog.setTitle("Reject Request");
        dialog.setHeaderText("Reject: " + selected.getFullName());
        dialog.setContentText("Reason (optional):");

        dialog.showAndWait().ifPresent(reason -> {
            try {
                boolean success = requestManager.reject(selected.getId(), reason);
                if (success) {
                    messageLabel.setStyle("-fx-text-fill: #27ae60; -fx-font-size: 13px;");
                    messageLabel.setText("Rejected: " + selected.getFullName() + " (email sent)");
                    loadPendingRequests();
                } else {
                    messageLabel.setStyle("-fx-text-fill: #e74c3c; -fx-font-size: 13px;");
                    messageLabel.setText("Failed to reject request.");
                }
            } catch (SQLException ex) {
                messageLabel.setStyle("-fx-text-fill: #e74c3c; -fx-font-size: 13px;");
                messageLabel.setText("Error: " + ex.getMessage());
            }
        });
    }
}
