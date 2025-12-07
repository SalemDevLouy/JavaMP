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
 * StudentDashboard - Interactive dashboard for students
 */
public class StudentDashboard {
    private final Stage stage;
    private final Runnable onLogout;
    private final User currentStudent;
    private final VBox root;
    
    private final EnrollmentService enrollmentService;
    private final CourseService courseService;
    private final AnnouncementService announcementService;
    
    private TableView<Enrollment> enrollmentsTable;
    private TableView<Course> availableCoursesTable;
    private TableView<Announcement> announcementsTable;
    private Label messageLabel;

    public StudentDashboard(Stage stage, Runnable onLogout, User currentStudent) {
        this.stage = stage;
        this.onLogout = onLogout;
        this.currentStudent = currentStudent;
        this.enrollmentService = new EnrollmentService();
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

        // Header
        HBox header = createHeader();
        
        // Tab pane for different views
        TabPane tabPane = new TabPane();
        tabPane.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);
        
        // My Enrollments tab
        Tab enrollmentsTab = new Tab("My Enrollments", createEnrollmentsView());
        
        // Available Courses tab
        Tab coursesTab = new Tab("Available Courses", createCoursesView());
        
        // Announcements tab
        Tab announcementsTab = new Tab("Announcements", createAnnouncementsView());
        
        tabPane.getTabs().addAll(enrollmentsTab, coursesTab, announcementsTab);
        
        // Message label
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
        header.setStyle("-fx-background-color: #3498db; -fx-background-radius: 5px;");
        
        Label titleLabel = new Label("🎓 Student Dashboard - " + currentStudent.getFullName());
        titleLabel.setStyle("-fx-font-size: 20px; -fx-font-weight: bold; -fx-text-fill: white;");
        
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        
        Button logoutBtn = new Button("Logout");
        logoutBtn.setStyle("-fx-background-color: #e74c3c; -fx-text-fill: white; -fx-font-weight: bold;");
        logoutBtn.setOnAction(e -> onLogout.run());
        
        header.getChildren().addAll(titleLabel, spacer, logoutBtn);
        return header;
    }

    private VBox createEnrollmentsView() {
        VBox view = new VBox(15);
        view.setPadding(new Insets(15));
        
        Label title = new Label("My Enrolled Courses & Grades");
        title.setStyle("-fx-font-size: 16px; -fx-font-weight: bold;");
        
        // Table for enrollments
        enrollmentsTable = new TableView<>();
        enrollmentsTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        
        TableColumn<Enrollment, String> codeCol = new TableColumn<>("Code");
        codeCol.setCellValueFactory(new PropertyValueFactory<>("courseCode"));
        codeCol.setPrefWidth(80);
        
        TableColumn<Enrollment, String> nameCol = new TableColumn<>("Course Name");
        nameCol.setCellValueFactory(new PropertyValueFactory<>("courseName"));
        nameCol.setPrefWidth(200);
        
        TableColumn<Enrollment, String> statusCol = new TableColumn<>("Status");
        statusCol.setCellValueFactory(new PropertyValueFactory<>("status"));
        statusCol.setPrefWidth(100);
        
        TableColumn<Enrollment, Double> gradeCol = new TableColumn<>("Grade");
        gradeCol.setCellValueFactory(new PropertyValueFactory<>("grade"));
        gradeCol.setPrefWidth(80);
        gradeCol.setCellFactory(col -> new TableCell<Enrollment, Double>() {
            @Override
            protected void updateItem(Double grade, boolean empty) {
                super.updateItem(grade, empty);
                if (empty || grade == null) {
                    setText("N/A");
                    setStyle("");
                } else {
                    setText(String.format("%.2f/20", grade));
                    if (grade >= 10) {
                        setStyle("-fx-text-fill: green; -fx-font-weight: bold;");
                    } else {
                        setStyle("-fx-text-fill: red; -fx-font-weight: bold;");
                    }
                }
            }
        });
        
        TableColumn<Enrollment, String> dateCol = new TableColumn<>("Enrolled Date");
        dateCol.setCellValueFactory(new PropertyValueFactory<>("enrollmentDate"));
        dateCol.setPrefWidth(120);
        
        enrollmentsTable.getColumns().addAll(codeCol, nameCol, statusCol, gradeCol, dateCol);
        
        // Buttons
        HBox buttonBox = new HBox(10);
        buttonBox.setAlignment(Pos.CENTER_LEFT);
        
        Button refreshBtn = new Button("🔄 Refresh");
        refreshBtn.setOnAction(e -> loadMyEnrollments());
        
        Button dropBtn = new Button("❌ Drop Selected Course");
        dropBtn.setStyle("-fx-background-color: #e74c3c; -fx-text-fill: white;");
        dropBtn.setOnAction(e -> dropSelectedCourse());
        
        buttonBox.getChildren().addAll(refreshBtn, dropBtn);
        
        view.getChildren().addAll(title, enrollmentsTable, buttonBox);
        VBox.setVgrow(enrollmentsTable, Priority.ALWAYS);
        
        return view;
    }

    private VBox createCoursesView() {
        VBox view = new VBox(15);
        view.setPadding(new Insets(15));
        
        Label title = new Label("Available Courses - Click to Enroll");
        title.setStyle("-fx-font-size: 16px; -fx-font-weight: bold;");
        
        // Table for available courses
        availableCoursesTable = new TableView<>();
        availableCoursesTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        
        TableColumn<Course, String> codeCol = new TableColumn<>("Code");
        codeCol.setCellValueFactory(new PropertyValueFactory<>("code"));
        codeCol.setPrefWidth(80);
        
        TableColumn<Course, String> nameCol = new TableColumn<>("Course Name");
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
        
        availableCoursesTable.getColumns().addAll(codeCol, nameCol, teacherCol, creditsCol, capacityCol);
        
        // Buttons
        HBox buttonBox = new HBox(10);
        buttonBox.setAlignment(Pos.CENTER_LEFT);
        
        Button refreshBtn = new Button("🔄 Refresh");
        refreshBtn.setOnAction(e -> loadAvailableCourses());
        
        Button enrollBtn = new Button("✅ Enroll in Selected Course");
        enrollBtn.setStyle("-fx-background-color: #27ae60; -fx-text-fill: white; -fx-font-weight: bold;");
        enrollBtn.setOnAction(e -> enrollInSelectedCourse());
        
        buttonBox.getChildren().addAll(refreshBtn, enrollBtn);
        
        view.getChildren().addAll(title, availableCoursesTable, buttonBox);
        VBox.setVgrow(availableCoursesTable, Priority.ALWAYS);
        
        return view;
    }

    private VBox createAnnouncementsView() {
        VBox view = new VBox(15);
        view.setPadding(new Insets(15));
        
        Label title = new Label("Announcements");
        title.setStyle("-fx-font-size: 16px; -fx-font-weight: bold;");
        
        // Table for announcements
        announcementsTable = new TableView<>();
        announcementsTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        
        TableColumn<Announcement, String> titleCol = new TableColumn<>("Title");
        titleCol.setCellValueFactory(new PropertyValueFactory<>("title"));
        titleCol.setPrefWidth(200);
        
        TableColumn<Announcement, String> contentCol = new TableColumn<>("Content");
        contentCol.setCellValueFactory(new PropertyValueFactory<>("content"));
        contentCol.setPrefWidth(300);
        
        TableColumn<Announcement, String> authorCol = new TableColumn<>("Posted By");
        authorCol.setCellValueFactory(new PropertyValueFactory<>("authorName"));
        authorCol.setPrefWidth(150);
        
        TableColumn<Announcement, String> dateCol = new TableColumn<>("Date");
        dateCol.setCellValueFactory(new PropertyValueFactory<>("createdAt"));
        dateCol.setPrefWidth(120);
        
        announcementsTable.getColumns().addAll(titleCol, contentCol, authorCol, dateCol);
        
        Button refreshBtn = new Button("🔄 Refresh");
        refreshBtn.setOnAction(e -> loadAnnouncements());
        
        view.getChildren().addAll(title, announcementsTable, refreshBtn);
        VBox.setVgrow(announcementsTable, Priority.ALWAYS);
        
        return view;
    }

    private void loadData() {
        loadMyEnrollments();
        loadAvailableCourses();
        loadAnnouncements();
    }

    private void loadMyEnrollments() {
        try {
            List<Enrollment> enrollments = enrollmentService.getMyEnrollments(currentStudent);
            enrollmentsTable.setItems(FXCollections.observableArrayList(enrollments));
            showMessage("Loaded " + enrollments.size() + " enrollments", "info");
        } catch (UnauthorizedException e) {
            showMessage("Error: " + e.getMessage(), "error");
        }
    }

    private void loadAvailableCourses() {
        try {
            List<Course> courses = courseService.getAllCourses(currentStudent);
            availableCoursesTable.setItems(FXCollections.observableArrayList(courses));
            showMessage("Loaded " + courses.size() + " available courses", "info");
        } catch (UnauthorizedException e) {
            showMessage("Error: " + e.getMessage(), "error");
        }
    }

    private void loadAnnouncements() {
        try {
            List<Announcement> announcements = announcementService.getMyAnnouncements(currentStudent);
            announcementsTable.setItems(FXCollections.observableArrayList(announcements));
            showMessage("Loaded " + announcements.size() + " announcements", "info");
        } catch (UnauthorizedException e) {
            showMessage("Error: " + e.getMessage(), "error");
        }
    }

    private void enrollInSelectedCourse() {
        Course selected = availableCoursesTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showMessage("Please select a course to enroll", "warning");
            return;
        }
        
        try {
            boolean success = enrollmentService.enrollStudent(
                currentStudent, 
                currentStudent.getId(), 
                selected.getId()
            );
            
            if (success) {
                showMessage("Successfully enrolled in " + selected.getName() + "!", "success");
                loadMyEnrollments();
                loadAvailableCourses();
            } else {
                showMessage("Failed to enroll in course", "error");
            }
        } catch (UnauthorizedException e) {
            showMessage("Not authorized: " + e.getMessage(), "error");
        } catch (IllegalArgumentException e) {
            showMessage("Cannot enroll: " + e.getMessage(), "warning");
        } catch (Exception e) {
            showMessage("Error: " + e.getMessage(), "error");
        }
    }

    private void dropSelectedCourse() {
        Enrollment selected = enrollmentsTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showMessage("Please select an enrollment to drop", "warning");
            return;
        }
        
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Confirm Drop");
        confirm.setHeaderText("Drop " + selected.getCourseName() + "?");
        confirm.setContentText("Are you sure you want to drop this course?");
        
        if (confirm.showAndWait().get() == ButtonType.OK) {
            try {
                boolean success = enrollmentService.dropEnrollment(
                    currentStudent, 
                    selected.getId(), 
                    selected.getCourseId()
                );
                
                if (success) {
                    showMessage("Successfully dropped " + selected.getCourseName(), "success");
                    loadMyEnrollments();
                    loadAvailableCourses();
                } else {
                    showMessage("Failed to drop course", "error");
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
