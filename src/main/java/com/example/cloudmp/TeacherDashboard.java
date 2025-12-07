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
 * TeacherDashboard - Interactive dashboard for teachers
 */
public class TeacherDashboard {
    private final Stage stage;
    private final Runnable onLogout;
    private final User currentTeacher;
    private final VBox root;
    
    private final CourseService courseService;
    private final EnrollmentService enrollmentService;
    private final AnnouncementService announcementService;
    
    private TableView<Course> myCoursesTable;
    private TableView<Enrollment> studentsTable;
    private TableView<Announcement> announcementsTable;
    private Label messageLabel;
    private Course selectedCourse;

    public TeacherDashboard(Stage stage, Runnable onLogout, User currentTeacher) {
        this.stage = stage;
        this.onLogout = onLogout;
        this.currentTeacher = currentTeacher;
        this.courseService = new CourseService();
        this.enrollmentService = new EnrollmentService();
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
        
        Tab coursesTab = new Tab("My Courses", createCoursesView());
        Tab studentsTab = new Tab("Students & Grades", createStudentsView());
        Tab announcementsTab = new Tab("Announcements", createAnnouncementsView());
        
        tabPane.getTabs().addAll(coursesTab, studentsTab, announcementsTab);
        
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
        header.setStyle("-fx-background-color: #9b59b6; -fx-background-radius: 5px;");
        
        Label titleLabel = new Label("👨‍🏫 Teacher Dashboard - " + currentTeacher.getFullName());
        titleLabel.setStyle("-fx-font-size: 20px; -fx-font-weight: bold; -fx-text-fill: white;");
        
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        
        Button logoutBtn = new Button("Logout");
        logoutBtn.setStyle("-fx-background-color: #e74c3c; -fx-text-fill: white; -fx-font-weight: bold;");
        logoutBtn.setOnAction(e -> onLogout.run());
        
        header.getChildren().addAll(titleLabel, spacer, logoutBtn);
        return header;
    }

    private VBox createCoursesView() {
        VBox view = new VBox(15);
        view.setPadding(new Insets(15));
        
        Label title = new Label("My Assigned Courses");
        title.setStyle("-fx-font-size: 16px; -fx-font-weight: bold;");
        
        myCoursesTable = new TableView<>();
        myCoursesTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        
        TableColumn<Course, String> codeCol = new TableColumn<>("Code");
        codeCol.setCellValueFactory(new PropertyValueFactory<>("code"));
        codeCol.setPrefWidth(80);
        
        TableColumn<Course, String> nameCol = new TableColumn<>("Course Name");
        nameCol.setCellValueFactory(new PropertyValueFactory<>("name"));
        nameCol.setPrefWidth(200);
        
        TableColumn<Course, Integer> creditsCol = new TableColumn<>("Credits");
        creditsCol.setCellValueFactory(new PropertyValueFactory<>("credits"));
        creditsCol.setPrefWidth(70);
        
        TableColumn<Course, String> enrolledCol = new TableColumn<>("Enrolled");
        enrolledCol.setCellValueFactory(data -> {
            Course c = data.getValue();
            return new javafx.beans.property.SimpleStringProperty(
                c.getCurrentStudents() + "/" + c.getMaxStudents()
            );
        });
        enrolledCol.setPrefWidth(100);
        
        TableColumn<Course, String> descCol = new TableColumn<>("Description");
        descCol.setCellValueFactory(new PropertyValueFactory<>("description"));
        descCol.setPrefWidth(250);
        
        myCoursesTable.getColumns().addAll(codeCol, nameCol, creditsCol, enrolledCol, descCol);
        
        Button refreshBtn = new Button("🔄 Refresh");
        refreshBtn.setOnAction(e -> loadMyCourses());
        
        view.getChildren().addAll(title, myCoursesTable, refreshBtn);
        VBox.setVgrow(myCoursesTable, Priority.ALWAYS);
        
        return view;
    }

    private VBox createStudentsView() {
        VBox view = new VBox(15);
        view.setPadding(new Insets(15));
        
        Label title = new Label("Students in Selected Course");
        title.setStyle("-fx-font-size: 16px; -fx-font-weight: bold;");
        
        // Course selector
        HBox courseSelector = new HBox(10);
        courseSelector.setAlignment(Pos.CENTER_LEFT);
        Label selectLabel = new Label("Select Course:");
        ComboBox<Course> courseCombo = new ComboBox<>();
        courseCombo.setPrefWidth(300);
        courseCombo.setOnAction(e -> {
            selectedCourse = courseCombo.getValue();
            if (selectedCourse != null) {
                loadStudentsForCourse(selectedCourse.getId());
            }
        });
        
        Button loadCoursesBtn = new Button("Load My Courses");
        loadCoursesBtn.setOnAction(e -> {
            try {
                List<Course> courses = courseService.getMyCourses(currentTeacher);
                courseCombo.setItems(FXCollections.observableArrayList(courses));
                showMessage("Loaded " + courses.size() + " courses", "info");
            } catch (Exception ex) {
                showMessage("Error loading courses: " + ex.getMessage(), "error");
            }
        });
        
        courseSelector.getChildren().addAll(selectLabel, courseCombo, loadCoursesBtn);
        
        // Students table
        studentsTable = new TableView<>();
        studentsTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        
        TableColumn<Enrollment, String> nameCol = new TableColumn<>("Student Name");
        nameCol.setCellValueFactory(new PropertyValueFactory<>("studentName"));
        nameCol.setPrefWidth(200);
        
        TableColumn<Enrollment, String> statusCol = new TableColumn<>("Status");
        statusCol.setCellValueFactory(new PropertyValueFactory<>("status"));
        statusCol.setPrefWidth(100);
        
        TableColumn<Enrollment, Double> gradeCol = new TableColumn<>("Grade");
        gradeCol.setCellValueFactory(new PropertyValueFactory<>("grade"));
        gradeCol.setPrefWidth(100);
        gradeCol.setCellFactory(col -> new TableCell<Enrollment, Double>() {
            @Override
            protected void updateItem(Double grade, boolean empty) {
                super.updateItem(grade, empty);
                if (empty || grade == null) {
                    setText("Not graded");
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
        
        studentsTable.getColumns().addAll(nameCol, statusCol, gradeCol, dateCol);
        
        // Grade entry
        HBox gradeBox = new HBox(10);
        gradeBox.setAlignment(Pos.CENTER_LEFT);
        Label gradeLabel = new Label("Enter Grade (0-20):");
        TextField gradeField = new TextField();
        gradeField.setPrefWidth(100);
        gradeField.setPromptText("15.5");
        
        Button enterGradeBtn = new Button("✅ Enter Grade");
        enterGradeBtn.setStyle("-fx-background-color: #27ae60; -fx-text-fill: white; -fx-font-weight: bold;");
        enterGradeBtn.setOnAction(e -> {
            Enrollment selected = studentsTable.getSelectionModel().getSelectedItem();
            if (selected == null) {
                showMessage("Please select a student", "warning");
                return;
            }
            
            try {
                double grade = Double.parseDouble(gradeField.getText());
                if (grade < 0 || grade > 20) {
                    showMessage("Grade must be between 0 and 20", "warning");
                    return;
                }
                
                boolean success = enrollmentService.updateGrade(
                    currentTeacher,
                    selected.getId(),
                    selectedCourse.getId(),
                    grade
                );
                
                if (success) {
                    showMessage("Grade updated successfully!", "success");
                    loadStudentsForCourse(selectedCourse.getId());
                    gradeField.clear();
                }
            } catch (NumberFormatException ex) {
                showMessage("Invalid grade format", "warning");
            } catch (UnauthorizedException ex) {
                showMessage("Not authorized: " + ex.getMessage(), "error");
            } catch (Exception ex) {
                showMessage("Error: " + ex.getMessage(), "error");
            }
        });
        
        gradeBox.getChildren().addAll(gradeLabel, gradeField, enterGradeBtn);
        
        view.getChildren().addAll(title, courseSelector, studentsTable, gradeBox);
        VBox.setVgrow(studentsTable, Priority.ALWAYS);
        
        return view;
    }

    private VBox createAnnouncementsView() {
        VBox view = new VBox(15);
        view.setPadding(new Insets(15));
        
        Label title = new Label("Create Announcement for Students");
        title.setStyle("-fx-font-size: 16px; -fx-font-weight: bold;");
        
        // Create form
        VBox createForm = new VBox(10);
        createForm.setPadding(new Insets(10));
        createForm.setStyle("-fx-background-color: white; -fx-background-radius: 5px;");
        
        Label titleLabel = new Label("Title:");
        TextField titleField = new TextField();
        titleField.setPromptText("Announcement title");
        
        Label contentLabel = new Label("Content:");
        TextArea contentArea = new TextArea();
        contentArea.setPromptText("Announcement content");
        contentArea.setPrefRowCount(3);
        
        Label audienceLabel = new Label("Target Audience:");
        ComboBox<String> audienceCombo = new ComboBox<>();
        audienceCombo.setItems(FXCollections.observableArrayList("students", "all"));
        audienceCombo.setValue("students");
        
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
                boolean success = announcementService.createAnnouncement(currentTeacher, ann);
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
        
        createForm.getChildren().addAll(titleLabel, titleField, contentLabel, contentArea, 
                                        audienceLabel, audienceCombo, createBtn);
        
        // Announcements list
        Label listTitle = new Label("My Posted Announcements");
        listTitle.setStyle("-fx-font-size: 14px; -fx-font-weight: bold;");
        
        announcementsTable = new TableView<>();
        announcementsTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        
        TableColumn<Announcement, String> annTitleCol = new TableColumn<>("Title");
        annTitleCol.setCellValueFactory(new PropertyValueFactory<>("title"));
        annTitleCol.setPrefWidth(150);
        
        TableColumn<Announcement, String> annContentCol = new TableColumn<>("Content");
        annContentCol.setCellValueFactory(new PropertyValueFactory<>("content"));
        annContentCol.setPrefWidth(300);
        
        TableColumn<Announcement, String> audienceCol = new TableColumn<>("Audience");
        audienceCol.setCellValueFactory(new PropertyValueFactory<>("targetAudience"));
        audienceCol.setPrefWidth(100);
        
        TableColumn<Announcement, String> dateCol = new TableColumn<>("Posted");
        dateCol.setCellValueFactory(new PropertyValueFactory<>("createdAt"));
        dateCol.setPrefWidth(120);
        
        announcementsTable.getColumns().addAll(annTitleCol, annContentCol, audienceCol, dateCol);
        
        Button refreshBtn = new Button("🔄 Refresh");
        refreshBtn.setOnAction(e -> loadAnnouncements());
        
        view.getChildren().addAll(title, createForm, listTitle, announcementsTable, refreshBtn);
        VBox.setVgrow(announcementsTable, Priority.ALWAYS);
        
        return view;
    }

    private void loadData() {
        loadMyCourses();
        loadAnnouncements();
    }

    private void loadMyCourses() {
        try {
            List<Course> courses = courseService.getMyCourses(currentTeacher);
            myCoursesTable.setItems(FXCollections.observableArrayList(courses));
            showMessage("Loaded " + courses.size() + " courses", "info");
        } catch (UnauthorizedException e) {
            showMessage("Error: " + e.getMessage(), "error");
        }
    }

    private void loadStudentsForCourse(int courseId) {
        try {
            List<Enrollment> enrollments = enrollmentService.getCourseEnrollments(currentTeacher, courseId);
            studentsTable.setItems(FXCollections.observableArrayList(enrollments));
            showMessage("Loaded " + enrollments.size() + " students", "info");
        } catch (UnauthorizedException e) {
            showMessage("Error: " + e.getMessage(), "error");
        }
    }

    private void loadAnnouncements() {
        try {
            List<Announcement> announcements = announcementService.getAllAnnouncements(currentTeacher);
            // Filter to show only teacher's announcements
            announcements.removeIf(a -> !a.getAuthorId().equals(currentTeacher.getId()));
            announcementsTable.setItems(FXCollections.observableArrayList(announcements));
            showMessage("Loaded " + announcements.size() + " announcements", "info");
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
