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
 * ManagerDashboard - Interactive dashboard for managers
 */
public class ManagerDashboard {
    private final Stage stage;
    private final Runnable onLogout;
    private final User currentManager;
    private final VBox root;
    
    private final DepartmentService departmentService;
    private final CourseService courseService;
    private final AnnouncementService announcementService;
    
    private TableView<Department> departmentsTable;
    private TableView<Course> coursesTable;
    private TableView<Announcement> announcementsTable;
    private Label messageLabel;

    public ManagerDashboard(Stage stage, Runnable onLogout, User currentManager) {
        this.stage = stage;
        this.onLogout = onLogout;
        this.currentManager = currentManager;
        this.departmentService = new DepartmentService();
        this.courseService = new CourseService();
        this.announcementService = new AnnouncementService();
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
        
        Tab departmentsTab = new Tab("Departments", createDepartmentsView());
        Tab coursesTab = new Tab("Courses", createCoursesView());
        Tab announcementsTab = new Tab("Announcements", createAnnouncementsView());
        
        tabPane.getTabs().addAll(departmentsTab, coursesTab, announcementsTab);
        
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
        header.setStyle("-fx-background-color: #e67e22; -fx-background-radius: 5px;");
        
        Label titleLabel = new Label("📊 Manager Dashboard - " + currentManager.getFullName());
        titleLabel.setStyle("-fx-font-size: 20px; -fx-font-weight: bold; -fx-text-fill: white;");
        
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        
        Button logoutBtn = new Button("Logout");
        logoutBtn.setStyle("-fx-background-color: #e74c3c; -fx-text-fill: white; -fx-font-weight: bold;");
        logoutBtn.setOnAction(e -> onLogout.run());
        
        header.getChildren().addAll(titleLabel, spacer, logoutBtn);
        return header;
    }

    private VBox createDepartmentsView() {
        VBox view = new VBox(15);
        view.setPadding(new Insets(15));
        
        Label title = new Label("Department Management");
        title.setStyle("-fx-font-size: 16px; -fx-font-weight: bold;");
        
        // Create form
        VBox createForm = new VBox(10);
        createForm.setPadding(new Insets(10));
        createForm.setStyle("-fx-background-color: white; -fx-background-radius: 5px;");
        createForm.setMaxWidth(500);
        
        Label formTitle = new Label("Create New Department");
        formTitle.setStyle("-fx-font-weight: bold;");
        
        TextField nameField = new TextField();
        nameField.setPromptText("Department Name (e.g., Computer Science)");
        
        TextField codeField = new TextField();
        codeField.setPromptText("Department Code (e.g., CS)");
        
        TextArea descArea = new TextArea();
        descArea.setPromptText("Description");
        descArea.setPrefRowCount(2);
        
        Button createBtn = new Button("➕ Create Department");
        createBtn.setStyle("-fx-background-color: #27ae60; -fx-text-fill: white; -fx-font-weight: bold;");
        createBtn.setOnAction(e -> {
            if (nameField.getText().isEmpty() || codeField.getText().isEmpty()) {
                showMessage("Name and code are required", "warning");
                return;
            }
            
            Department dept = new Department();
            dept.setName(nameField.getText());
            dept.setCode(codeField.getText().toUpperCase());
            dept.setDescription(descArea.getText());
            
            try {
                boolean success = departmentService.createDepartment(currentManager, dept);
                if (success) {
                    showMessage("Department created successfully!", "success");
                    nameField.clear();
                    codeField.clear();
                    descArea.clear();
                    loadDepartments();
                }
            } catch (UnauthorizedException ex) {
                showMessage("Not authorized: " + ex.getMessage(), "error");
            } catch (Exception ex) {
                showMessage("Error: " + ex.getMessage(), "error");
            }
        });
        
        createForm.getChildren().addAll(formTitle, nameField, codeField, descArea, createBtn);
        
        // Table
        departmentsTable = new TableView<>();
        departmentsTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        
        TableColumn<Department, String> codeCol = new TableColumn<>("Code");
        codeCol.setCellValueFactory(new PropertyValueFactory<>("code"));
        codeCol.setPrefWidth(80);
        
        TableColumn<Department, String> nameCol = new TableColumn<>("Name");
        nameCol.setCellValueFactory(new PropertyValueFactory<>("name"));
        nameCol.setPrefWidth(200);
        
        TableColumn<Department, String> managerCol = new TableColumn<>("Manager");
        managerCol.setCellValueFactory(new PropertyValueFactory<>("managerName"));
        managerCol.setPrefWidth(150);
        
        TableColumn<Department, String> descCol = new TableColumn<>("Description");
        descCol.setCellValueFactory(new PropertyValueFactory<>("description"));
        descCol.setPrefWidth(300);
        
        departmentsTable.getColumns().addAll(codeCol, nameCol, managerCol, descCol);
        
        HBox buttonBox = new HBox(10);
        Button refreshBtn = new Button("🔄 Refresh");
        refreshBtn.setOnAction(e -> loadDepartments());
        
        Button deleteBtn = new Button("❌ Delete Selected");
        deleteBtn.setStyle("-fx-background-color: #e74c3c; -fx-text-fill: white;");
        deleteBtn.setOnAction(e -> deleteDepartment());
        
        buttonBox.getChildren().addAll(refreshBtn, deleteBtn);
        
        view.getChildren().addAll(title, createForm, departmentsTable, buttonBox);
        VBox.setVgrow(departmentsTable, Priority.ALWAYS);
        
        return view;
    }

    private VBox createCoursesView() {
        VBox view = new VBox(15);
        view.setPadding(new Insets(15));
        
        Label title = new Label("Course Management");
        title.setStyle("-fx-font-size: 16px; -fx-font-weight: bold;");
        
        // Create form
        VBox createForm = new VBox(10);
        createForm.setPadding(new Insets(10));
        createForm.setStyle("-fx-background-color: white; -fx-background-radius: 5px;");
        createForm.setMaxWidth(500);
        
        Label formTitle = new Label("Create New Course");
        formTitle.setStyle("-fx-font-weight: bold;");
        
        TextField nameField = new TextField();
        nameField.setPromptText("Course Name");
        
        TextField codeField = new TextField();
        codeField.setPromptText("Course Code (e.g., CS101)");
        
        ComboBox<Department> deptCombo = new ComboBox<>();
        deptCombo.setPromptText("Select Department");
        deptCombo.setPrefWidth(300);
        
        TextField creditsField = new TextField();
        creditsField.setPromptText("Credits (e.g., 3)");
        
        TextField maxStudentsField = new TextField();
        maxStudentsField.setPromptText("Max Students (e.g., 30)");
        
        TextArea descArea = new TextArea();
        descArea.setPromptText("Description");
        descArea.setPrefRowCount(2);
        
        Button loadDeptsBtn = new Button("Load Departments");
        loadDeptsBtn.setOnAction(e -> {
            try {
                List<Department> depts = departmentService.getAllDepartments(currentManager);
                deptCombo.setItems(FXCollections.observableArrayList(depts));
            } catch (Exception ex) {
                showMessage("Error loading departments: " + ex.getMessage(), "error");
            }
        });
        
        Button createBtn = new Button("➕ Create Course");
        createBtn.setStyle("-fx-background-color: #27ae60; -fx-text-fill: white; -fx-font-weight: bold;");
        createBtn.setOnAction(e -> {
            if (nameField.getText().isEmpty() || codeField.getText().isEmpty() || deptCombo.getValue() == null) {
                showMessage("Name, code, and department are required", "warning");
                return;
            }
            
            Course course = new Course();
            course.setName(nameField.getText());
            course.setCode(codeField.getText().toUpperCase());
            course.setDepartmentId(deptCombo.getValue().getId());
            course.setDescription(descArea.getText());
            
            try {
                course.setCredits(Integer.parseInt(creditsField.getText()));
                course.setMaxStudents(Integer.parseInt(maxStudentsField.getText()));
            } catch (NumberFormatException ex) {
                showMessage("Credits and max students must be numbers", "warning");
                return;
            }
            
            try {
                boolean success = courseService.createCourse(currentManager, course);
                if (success) {
                    showMessage("Course created successfully!", "success");
                    nameField.clear();
                    codeField.clear();
                    creditsField.clear();
                    maxStudentsField.clear();
                    descArea.clear();
                    loadCourses();
                }
            } catch (UnauthorizedException ex) {
                showMessage("Not authorized: " + ex.getMessage(), "error");
            } catch (Exception ex) {
                showMessage("Error: " + ex.getMessage(), "error");
            }
        });
        
        createForm.getChildren().addAll(formTitle, nameField, codeField, deptCombo, loadDeptsBtn,
                                        creditsField, maxStudentsField, descArea, createBtn);
        
        // Table
        coursesTable = new TableView<>();
        coursesTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        
        TableColumn<Course, String> codeCol = new TableColumn<>("Code");
        codeCol.setCellValueFactory(new PropertyValueFactory<>("code"));
        codeCol.setPrefWidth(80);
        
        TableColumn<Course, String> nameCol = new TableColumn<>("Name");
        nameCol.setCellValueFactory(new PropertyValueFactory<>("name"));
        nameCol.setPrefWidth(200);
        
        TableColumn<Course, String> teacherCol = new TableColumn<>("Teacher");
        teacherCol.setCellValueFactory(new PropertyValueFactory<>("teacherName"));
        teacherCol.setPrefWidth(150);
        
        TableColumn<Course, Integer> creditsCol = new TableColumn<>("Credits");
        creditsCol.setCellValueFactory(new PropertyValueFactory<>("credits"));
        creditsCol.setPrefWidth(70);
        
        TableColumn<Course, String> capacityCol = new TableColumn<>("Capacity");
        capacityCol.setCellValueFactory(data -> {
            Course c = data.getValue();
            return new javafx.beans.property.SimpleStringProperty(
                c.getCurrentStudents() + "/" + c.getMaxStudents()
            );
        });
        capacityCol.setPrefWidth(100);
        
        coursesTable.getColumns().addAll(codeCol, nameCol, teacherCol, creditsCol, capacityCol);
        
        HBox buttonBox = new HBox(10);
        Button refreshBtn = new Button("🔄 Refresh");
        refreshBtn.setOnAction(e -> loadCourses());
        
        Button deleteBtn = new Button("❌ Delete Selected");
        deleteBtn.setStyle("-fx-background-color: #e74c3c; -fx-text-fill: white;");
        deleteBtn.setOnAction(e -> deleteCourse());
        
        buttonBox.getChildren().addAll(refreshBtn, deleteBtn);
        
        view.getChildren().addAll(title, createForm, coursesTable, buttonBox);
        VBox.setVgrow(coursesTable, Priority.ALWAYS);
        
        return view;
    }

    private VBox createAnnouncementsView() {
        VBox view = new VBox(15);
        view.setPadding(new Insets(15));
        
        Label title = new Label("Post Announcements");
        title.setStyle("-fx-font-size: 16px; -fx-font-weight: bold;");
        
        VBox createForm = new VBox(10);
        createForm.setPadding(new Insets(10));
        createForm.setStyle("-fx-background-color: white; -fx-background-radius: 5px;");
        
        TextField titleField = new TextField();
        titleField.setPromptText("Announcement title");
        
        TextArea contentArea = new TextArea();
        contentArea.setPromptText("Announcement content");
        contentArea.setPrefRowCount(3);
        
        ComboBox<String> audienceCombo = new ComboBox<>();
        audienceCombo.setItems(FXCollections.observableArrayList("all", "students", "teachers", "workers"));
        audienceCombo.setValue("all");
        
        Button createBtn = new Button("📢 Post Announcement");
        createBtn.setStyle("-fx-background-color: #3498db; -fx-text-fill: white; -fx-font-weight: bold;");
        createBtn.setOnAction(e -> {
            if (titleField.getText().isEmpty() || contentArea.getText().isEmpty()) {
                showMessage("Title and content are required", "warning");
                return;
            }
            
            Announcement ann = new Announcement();
            ann.setTitle(titleField.getText());
            ann.setContent(contentArea.getText());
            ann.setTargetAudience(audienceCombo.getValue());
            
            try {
                boolean success = announcementService.createAnnouncement(currentManager, ann);
                if (success) {
                    showMessage("Announcement posted successfully!", "success");
                    titleField.clear();
                    contentArea.clear();
                    loadAnnouncements();
                }
            } catch (UnauthorizedException ex) {
                showMessage("Not authorized: " + ex.getMessage(), "error");
            } catch (Exception ex) {
                showMessage("Error: " + ex.getMessage(), "error");
            }
        });
        
        createForm.getChildren().addAll(titleField, contentArea, audienceCombo, createBtn);
        
        announcementsTable = new TableView<>();
        announcementsTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        
        TableColumn<Announcement, String> annTitleCol = new TableColumn<>("Title");
        annTitleCol.setCellValueFactory(new PropertyValueFactory<>("title"));
        annTitleCol.setPrefWidth(150);
        
        TableColumn<Announcement, String> contentCol = new TableColumn<>("Content");
        contentCol.setCellValueFactory(new PropertyValueFactory<>("content"));
        contentCol.setPrefWidth(300);
        
        TableColumn<Announcement, String> audienceCol = new TableColumn<>("Audience");
        audienceCol.setCellValueFactory(new PropertyValueFactory<>("targetAudience"));
        audienceCol.setPrefWidth(100);
        
        TableColumn<Announcement, String> dateCol = new TableColumn<>("Posted");
        dateCol.setCellValueFactory(new PropertyValueFactory<>("createdAt"));
        dateCol.setPrefWidth(120);
        
        announcementsTable.getColumns().addAll(annTitleCol, contentCol, audienceCol, dateCol);
        
        Button refreshBtn = new Button("🔄 Refresh");
        refreshBtn.setOnAction(e -> loadAnnouncements());
        
        view.getChildren().addAll(title, createForm, announcementsTable, refreshBtn);
        VBox.setVgrow(announcementsTable, Priority.ALWAYS);
        
        return view;
    }

    private void loadData() {
        loadDepartments();
        loadCourses();
        loadAnnouncements();
    }

    private void loadDepartments() {
        try {
            List<Department> depts = departmentService.getAllDepartments(currentManager);
            departmentsTable.setItems(FXCollections.observableArrayList(depts));
            showMessage("Loaded " + depts.size() + " departments", "info");
        } catch (UnauthorizedException e) {
            showMessage("Error: " + e.getMessage(), "error");
        }
    }

    private void loadCourses() {
        try {
            List<Course> courses = courseService.getAllCourses(currentManager);
            coursesTable.setItems(FXCollections.observableArrayList(courses));
            showMessage("Loaded " + courses.size() + " courses", "info");
        } catch (UnauthorizedException e) {
            showMessage("Error: " + e.getMessage(), "error");
        }
    }

    private void loadAnnouncements() {
        try {
            List<Announcement> announcements = announcementService.getAllAnnouncements(currentManager);
            announcementsTable.setItems(FXCollections.observableArrayList(announcements));
            showMessage("Loaded " + announcements.size() + " announcements", "info");
        } catch (UnauthorizedException e) {
            showMessage("Error: " + e.getMessage(), "error");
        }
    }

    private void deleteDepartment() {
        Department selected = departmentsTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showMessage("Please select a department to delete", "warning");
            return;
        }
        
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Confirm Delete");
        confirm.setHeaderText("Delete " + selected.getName() + "?");
        confirm.setContentText("This action cannot be undone.");
        
        if (confirm.showAndWait().get() == ButtonType.OK) {
            try {
                boolean success = departmentService.deleteDepartment(currentManager, selected.getId());
                if (success) {
                    showMessage("Department deleted successfully", "success");
                    loadDepartments();
                }
            } catch (UnauthorizedException e) {
                showMessage("Not authorized: " + e.getMessage(), "error");
            } catch (Exception e) {
                showMessage("Error: " + e.getMessage(), "error");
            }
        }
    }

    private void deleteCourse() {
        Course selected = coursesTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showMessage("Please select a course to delete", "warning");
            return;
        }
        
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Confirm Delete");
        confirm.setHeaderText("Delete " + selected.getName() + "?");
        confirm.setContentText("This action cannot be undone.");
        
        if (confirm.showAndWait().get() == ButtonType.OK) {
            try {
                boolean success = courseService.deleteCourse(currentManager, selected.getId());
                if (success) {
                    showMessage("Course deleted successfully", "success");
                    loadCourses();
                }
            } catch (UnauthorizedException e) {
                showMessage("Not authorized: " + e.getMessage(), "error");
            } catch (Exception e) {
                showMessage("Error: " + e.getMessage(), "error");
            }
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
