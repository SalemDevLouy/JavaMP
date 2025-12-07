package com.example.cloudmp;

import com.example.cloudmp.model.*;
import com.example.cloudmp.service.*;
import com.example.cloudmp.service.PermissionService.UnauthorizedException;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;
import javafx.stage.Stage;

import java.util.List;

/**
 * WorkerDashboard - Interactive dashboard for workers
 */
public class WorkerDashboard {
    private final Stage stage;
    private final Runnable onLogout;
    private final User currentWorker;
    private final VBox root;
    
    private final TaskService taskService;
    private final ClassroomService classroomService;
    
    private TableView<Task> tasksTable;
    private TableView<Classroom> classroomsTable;
    private Label messageLabel;

    public WorkerDashboard(Stage stage, Runnable onLogout, User currentWorker) {
        this.stage = stage;
        this.onLogout = onLogout;
        this.currentWorker = currentWorker;
        this.taskService = new TaskService();
        this.classroomService = new ClassroomService();
        this.root = createDashboard();
        loadData();
    }

    public VBox getView() {
        return root;
    }

    private VBox createDashboard() {
        VBox dashboard = new VBox(20);
        dashboard.setPadding(new Insets(20));
        dashboard.setStyle("-fx-background-color: #ecf0f1;");

        HBox header = createHeader();
        
        TabPane tabPane = new TabPane();
        tabPane.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);
        
        Tab tasksTab = new Tab("My Tasks", createTasksView());
        Tab classroomsTab = new Tab("Classroom Management", createClassroomsView());
        
        tabPane.getTabs().addAll(tasksTab, classroomsTab);
        
        messageLabel = new Label();
        messageLabel.setWrapText(true);
        messageLabel.setMaxWidth(Double.MAX_VALUE);
        messageLabel.setStyle("-fx-padding: 10px; -fx-background-radius: 5px;");
        
        dashboard.getChildren().addAll(header, tabPane, messageLabel);
        VBox.setVgrow(tabPane, Priority.ALWAYS);
        
        return dashboard;
    }

    private HBox createHeader() {
        HBox header = new HBox(20);
        header.setPadding(new Insets(10));
        header.setAlignment(Pos.CENTER_LEFT);
        header.setStyle("-fx-background-color: #95a5a6; -fx-background-radius: 5px;");
        
        Label titleLabel = new Label("🔧 Worker Dashboard - " + currentWorker.getFullName());
        titleLabel.setStyle("-fx-font-size: 20px; -fx-font-weight: bold; -fx-text-fill: white;");
        
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        
        Button logoutBtn = new Button("Logout");
        logoutBtn.setStyle("-fx-background-color: #e74c3c; -fx-text-fill: white; -fx-font-weight: bold;");
        logoutBtn.setOnAction(e -> onLogout.run());
        
        header.getChildren().addAll(titleLabel, spacer, logoutBtn);
        return header;
    }

    private VBox createTasksView() {
        VBox view = new VBox(15);
        view.setPadding(new Insets(15));
        
        Label title = new Label("My Tasks");
        title.setStyle("-fx-font-size: 16px; -fx-font-weight: bold;");
        
        Label infoLabel = new Label("View and update your assigned tasks");
        infoLabel.setStyle("-fx-text-fill: #7f8c8d;");
        
        // Table
        tasksTable = new TableView<>();
        tasksTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        
        TableColumn<Task, String> titleCol = new TableColumn<>("Title");
        titleCol.setCellValueFactory(new PropertyValueFactory<>("title"));
        titleCol.setPrefWidth(150);
        
        TableColumn<Task, String> descCol = new TableColumn<>("Description");
        descCol.setCellValueFactory(new PropertyValueFactory<>("description"));
        descCol.setPrefWidth(250);
        
        TableColumn<Task, String> statusCol = new TableColumn<>("Status");
        statusCol.setCellValueFactory(new PropertyValueFactory<>("status"));
        statusCol.setPrefWidth(120);
        statusCol.setCellFactory(col -> new TableCell<Task, String>() {
            @Override
            protected void updateItem(String status, boolean empty) {
                super.updateItem(status, empty);
                if (empty || status == null) {
                    setText(null);
                    setStyle("");
                } else {
                    setText(status);
                    switch (status.toLowerCase()) {
                        case "completed":
                            setStyle("-fx-background-color: #d4edda; -fx-text-fill: #155724;");
                            break;
                        case "in_progress":
                            setStyle("-fx-background-color: #fff3cd; -fx-text-fill: #856404;");
                            break;
                        case "pending":
                            setStyle("-fx-background-color: #d1ecf1; -fx-text-fill: #0c5460;");
                            break;
                        default:
                            setStyle("");
                    }
                }
            }
        });
        
        TableColumn<Task, String> priorityCol = new TableColumn<>("Priority");
        priorityCol.setCellValueFactory(new PropertyValueFactory<>("priority"));
        priorityCol.setPrefWidth(100);
        
        TableColumn<Task, String> dueDateCol = new TableColumn<>("Due Date");
        dueDateCol.setCellValueFactory(new PropertyValueFactory<>("dueDate"));
        dueDateCol.setPrefWidth(100);
        
        tasksTable.getColumns().addAll(titleCol, descCol, statusCol, priorityCol, dueDateCol);
        
        // Update status form
        VBox updateForm = new VBox(10);
        updateForm.setPadding(new Insets(10));
        updateForm.setStyle("-fx-background-color: white; -fx-background-radius: 5px;");
        
        Label updateLabel = new Label("Update Selected Task");
        updateLabel.setStyle("-fx-font-weight: bold;");
        
        HBox statusBox = new HBox(10);
        statusBox.setAlignment(Pos.CENTER_LEFT);
        
        Label statusLabel = new Label("New Status:");
        ComboBox<String> statusCombo = new ComboBox<>();
        statusCombo.setItems(FXCollections.observableArrayList("pending", "in_progress", "completed"));
        statusCombo.setValue("in_progress");
        
        Button updateBtn = new Button("✔️ Update Status");
        updateBtn.setStyle("-fx-background-color: #3498db; -fx-text-fill: white; -fx-font-weight: bold;");
        updateBtn.setOnAction(e -> {
            Task selected = tasksTable.getSelectionModel().getSelectedItem();
            if (selected == null) {
                showMessage("Please select a task to update", "warning");
                return;
            }
            
            try {
                boolean success = taskService.updateTaskStatus(currentWorker, selected.getId(), statusCombo.getValue());
                if (success) {
                    showMessage("Task status updated to: " + statusCombo.getValue(), "success");
                    loadTasks();
                }
            } catch (UnauthorizedException ex) {
                showMessage("Not authorized: " + ex.getMessage(), "error");
            } catch (Exception ex) {
                showMessage("Error: " + ex.getMessage(), "error");
            }
        });
        
        statusBox.getChildren().addAll(statusLabel, statusCombo, updateBtn);
        updateForm.getChildren().addAll(updateLabel, statusBox);
        
        HBox buttonBox = new HBox(10);
        Button refreshBtn = new Button("🔄 Refresh");
        refreshBtn.setOnAction(e -> loadTasks());
        
        buttonBox.getChildren().add(refreshBtn);
        
        view.getChildren().addAll(title, infoLabel, tasksTable, updateForm, buttonBox);
        VBox.setVgrow(tasksTable, Priority.ALWAYS);
        
        return view;
    }

    private VBox createClassroomsView() {
        VBox view = new VBox(15);
        view.setPadding(new Insets(15));
        
        Label title = new Label("Classroom Management");
        title.setStyle("-fx-font-size: 16px; -fx-font-weight: bold;");
        
        Label infoLabel = new Label("View and update classroom status");
        infoLabel.setStyle("-fx-text-fill: #7f8c8d;");
        
        // Table
        classroomsTable = new TableView<>();
        classroomsTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        
        TableColumn<Classroom, String> nameCol = new TableColumn<>("Room");
        nameCol.setCellValueFactory(new PropertyValueFactory<>("name"));
        nameCol.setPrefWidth(100);
        
        TableColumn<Classroom, String> buildingCol = new TableColumn<>("Building");
        buildingCol.setCellValueFactory(new PropertyValueFactory<>("building"));
        buildingCol.setPrefWidth(100);
        
        TableColumn<Classroom, Integer> capacityCol = new TableColumn<>("Capacity");
        capacityCol.setCellValueFactory(new PropertyValueFactory<>("capacity"));
        capacityCol.setPrefWidth(80);
        
        TableColumn<Classroom, String> statusCol = new TableColumn<>("Status");
        statusCol.setCellValueFactory(new PropertyValueFactory<>("status"));
        statusCol.setPrefWidth(120);
        statusCol.setCellFactory(col -> new TableCell<Classroom, String>() {
            @Override
            protected void updateItem(String status, boolean empty) {
                super.updateItem(status, empty);
                if (empty || status == null) {
                    setText(null);
                    setStyle("");
                } else {
                    setText(status);
                    switch (status.toLowerCase()) {
                        case "available":
                            setStyle("-fx-background-color: #d4edda; -fx-text-fill: #155724;");
                            break;
                        case "maintenance":
                            setStyle("-fx-background-color: #f8d7da; -fx-text-fill: #721c24;");
                            break;
                        case "occupied":
                            setStyle("-fx-background-color: #fff3cd; -fx-text-fill: #856404;");
                            break;
                        default:
                            setStyle("");
                    }
                }
            }
        });
        
        TableColumn<Classroom, String> equipmentCol = new TableColumn<>("Equipment");
        equipmentCol.setCellValueFactory(new PropertyValueFactory<>("equipment"));
        equipmentCol.setPrefWidth(200);
        
        classroomsTable.getColumns().addAll(nameCol, buildingCol, capacityCol, statusCol, equipmentCol);
        
        // Update status form
        VBox updateForm = new VBox(10);
        updateForm.setPadding(new Insets(10));
        updateForm.setStyle("-fx-background-color: white; -fx-background-radius: 5px;");
        
        Label updateLabel = new Label("Update Selected Classroom");
        updateLabel.setStyle("-fx-font-weight: bold;");
        
        HBox statusBox = new HBox(10);
        statusBox.setAlignment(Pos.CENTER_LEFT);
        
        Label statusLabel = new Label("New Status:");
        ComboBox<String> statusCombo = new ComboBox<>();
        statusCombo.setItems(FXCollections.observableArrayList("available", "occupied", "maintenance"));
        statusCombo.setValue("available");
        
        Button updateBtn = new Button("✔️ Update Status");
        updateBtn.setStyle("-fx-background-color: #27ae60; -fx-text-fill: white; -fx-font-weight: bold;");
        updateBtn.setOnAction(e -> {
            Classroom selected = classroomsTable.getSelectionModel().getSelectedItem();
            if (selected == null) {
                showMessage("Please select a classroom to update", "warning");
                return;
            }
            
            try {
                boolean success = classroomService.updateClassroomStatus(currentWorker, selected.getId(), statusCombo.getValue());
                if (success) {
                    showMessage("Classroom status updated to: " + statusCombo.getValue(), "success");
                    loadClassrooms();
                }
            } catch (UnauthorizedException ex) {
                showMessage("Not authorized: " + ex.getMessage(), "error");
            } catch (Exception ex) {
                showMessage("Error: " + ex.getMessage(), "error");
            }
        });
        
        statusBox.getChildren().addAll(statusLabel, statusCombo, updateBtn);
        updateForm.getChildren().addAll(updateLabel, statusBox);
        
        HBox buttonBox = new HBox(10);
        Button refreshBtn = new Button("🔄 Refresh");
        refreshBtn.setOnAction(e -> loadClassrooms());
        
        buttonBox.getChildren().add(refreshBtn);
        
        view.getChildren().addAll(title, infoLabel, classroomsTable, updateForm, buttonBox);
        VBox.setVgrow(classroomsTable, Priority.ALWAYS);
        
        return view;
    }

    private void loadData() {
        loadTasks();
        loadClassrooms();
    }

    private void loadTasks() {
        try {
            List<Task> tasks = taskService.getMyTasks(currentWorker);
            tasksTable.setItems(FXCollections.observableArrayList(tasks));
            showMessage("Loaded " + tasks.size() + " tasks", "info");
        } catch (UnauthorizedException e) {
            showMessage("Error: " + e.getMessage(), "error");
        }
    }

    private void loadClassrooms() {
        try {
            List<Classroom> classrooms = classroomService.getAllClassrooms(currentWorker);
            classroomsTable.setItems(FXCollections.observableArrayList(classrooms));
            showMessage("Loaded " + classrooms.size() + " classrooms", "info");
        } catch (UnauthorizedException e) {
            showMessage("Error: " + e.getMessage(), "error");
        }
    }

    private void showMessage(String message, String type) {
        messageLabel.setText(message);
        switch (type) {
            case "success":
                messageLabel.setStyle("-fx-background-color: #d4edda; -fx-text-fill: #155724; -fx-padding: 10px; -fx-background-radius: 5px;");
                break;
            case "error":
                messageLabel.setStyle("-fx-background-color: #f8d7da; -fx-text-fill: #721c24; -fx-padding: 10px; -fx-background-radius: 5px;");
                break;
            case "warning":
                messageLabel.setStyle("-fx-background-color: #fff3cd; -fx-text-fill: #856404; -fx-padding: 10px; -fx-background-radius: 5px;");
                break;
            default:
                messageLabel.setStyle("-fx-background-color: #d1ecf1; -fx-text-fill: #0c5460; -fx-padding: 10px; -fx-background-radius: 5px;");
        }
    }
}
