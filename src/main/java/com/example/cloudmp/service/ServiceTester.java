package com.example.cloudmp.service;

import com.example.cloudmp.model.*;
import com.example.cloudmp.service.PermissionService.UnauthorizedException;

/**
 * ServiceTester - Demonstrates CRUD operations with role-based permissions
 * Run this to test authorization logic for different roles
 */
public class ServiceTester {
    
    private final DepartmentService departmentService;
    private final CourseService courseService;
    private final EnrollmentService enrollmentService;
    private final TaskService taskService;
    private final ClassroomService classroomService;
    private final AnnouncementService announcementService;
    
    public ServiceTester() {
        this.departmentService = new DepartmentService();
        this.courseService = new CourseService();
        this.enrollmentService = new EnrollmentService();
        this.taskService = new TaskService();
        this.classroomService = new ClassroomService();
        this.announcementService = new AnnouncementService();
    }
    
    /**
     * Test department operations with different roles
     */
    public void testDepartmentOperations() {
        System.out.println("\n========== TESTING DEPARTMENT OPERATIONS ==========\n");
        
        // Create test users
        User admin = createTestUser(1, "Admin User", "Administrateur");
        User manager = createTestUser(2, "Manager User", "Gestionnaire");
        User teacher = createTestUser(3, "Teacher User", "Enseignant");
        User student = createTestUser(4, "Student User", "Etudiant");
        
        // Test view (everyone can view)
        testOperation("Admin VIEW departments", () -> 
            departmentService.getAllDepartments(admin));
        testOperation("Student VIEW departments", () -> 
            departmentService.getAllDepartments(student));
        
        // Test create (only Admin/Manager)
        Department newDept = new Department();
        newDept.setName("Test Department");
        newDept.setCode("TEST");
        
        testOperation("Admin CREATE department", () -> 
            departmentService.createDepartment(admin, newDept));
        testOperation("Manager CREATE department", () -> 
            departmentService.createDepartment(manager, newDept));
        testOperation("Teacher CREATE department (SHOULD FAIL)", () -> 
            departmentService.createDepartment(teacher, newDept));
        testOperation("Student CREATE department (SHOULD FAIL)", () -> 
            departmentService.createDepartment(student, newDept));
    }
    
    /**
     * Test course operations with different roles
     */
    public void testCourseOperations() {
        System.out.println("\n========== TESTING COURSE OPERATIONS ==========\n");
        
        User admin = createTestUser(1, "Admin User", "Administrateur");
        User manager = createTestUser(2, "Manager User", "Gestionnaire");
        User teacher = createTestUser(3, "Teacher User", "Enseignant");
        User student = createTestUser(4, "Student User", "Etudiant");
        
        // Test view (everyone can view)
        testOperation("Student VIEW courses", () -> 
            courseService.getAllCourses(student));
        
        // Test create (only Admin/Manager)
        Course newCourse = new Course();
        newCourse.setName("Test Course");
        newCourse.setCode("TEST101");
        newCourse.setDepartmentId(1);
        newCourse.setCredits(3);
        newCourse.setMaxStudents(30);
        
        testOperation("Admin CREATE course", () -> 
            courseService.createCourse(admin, newCourse));
        testOperation("Manager CREATE course", () -> 
            courseService.createCourse(manager, newCourse));
        testOperation("Teacher CREATE course (SHOULD FAIL)", () -> 
            courseService.createCourse(teacher, newCourse));
        
        // Test assign teacher (only Admin/Manager)
        testOperation("Admin ASSIGN teacher", () -> 
            courseService.assignTeacher(admin, 1, 3));
        testOperation("Teacher ASSIGN teacher (SHOULD FAIL)", () -> 
            courseService.assignTeacher(teacher, 1, 3));
    }
    
    /**
     * Test enrollment operations with different roles
     */
    public void testEnrollmentOperations() {
        System.out.println("\n========== TESTING ENROLLMENT OPERATIONS ==========\n");
        
        User admin = createTestUser(1, "Admin User", "Administrateur");
        User teacher = createTestUser(3, "Teacher User", "Enseignant");
        User student1 = createTestUser(4, "Student User", "Etudiant");
        User student2 = createTestUser(5, "Another Student", "Etudiant");
        
        // Test student enrollment
        testOperation("Student ENROLL self", () -> 
            enrollmentService.enrollStudent(student1, 4, 1));
        testOperation("Student ENROLL other (SHOULD FAIL)", () -> 
            enrollmentService.enrollStudent(student1, 5, 1));
        
        // Test view enrollments
        testOperation("Student VIEW own enrollments", () -> 
            enrollmentService.getStudentEnrollments(student1, 4));
        testOperation("Student VIEW other's enrollments (SHOULD FAIL)", () -> 
            enrollmentService.getStudentEnrollments(student1, 5));
        testOperation("Teacher VIEW course enrollments", () -> 
            enrollmentService.getCourseEnrollments(teacher, 1));
        
        // Test grade entry
        testOperation("Teacher UPDATE grade", () -> 
            enrollmentService.updateGrade(teacher, 1, 1, 15.5));
        testOperation("Student UPDATE grade (SHOULD FAIL)", () -> 
            enrollmentService.updateGrade(student1, 1, 1, 20.0));
    }
    
    /**
     * Test task operations with different roles
     */
    public void testTaskOperations() {
        System.out.println("\n========== TESTING TASK OPERATIONS ==========\n");
        
        User admin = createTestUser(1, "Admin User", "Administrateur");
        User manager = createTestUser(2, "Manager User", "Gestionnaire");
        User worker1 = createTestUser(6, "Worker User", "Travailleur");
        User worker2 = createTestUser(7, "Another Worker", "Travailleur");
        User student = createTestUser(4, "Student User", "Etudiant");
        
        // Test create task (only Admin/Manager)
        Task newTask = new Task();
        newTask.setWorkerId(6);
        newTask.setTitle("Fix Projector");
        newTask.setDescription("Repair projector in room A-101");
        newTask.setPriority("high");
        
        testOperation("Admin CREATE task", () -> 
            taskService.createTask(admin, newTask));
        testOperation("Manager CREATE task", () -> 
            taskService.createTask(manager, newTask));
        testOperation("Worker CREATE task (SHOULD FAIL)", () -> 
            taskService.createTask(worker1, newTask));
        
        // Test view tasks
        testOperation("Worker VIEW own tasks", () -> 
            taskService.getWorkerTasks(worker1, 6));
        testOperation("Worker VIEW other's tasks (SHOULD FAIL)", () -> 
            taskService.getWorkerTasks(worker1, 7));
        testOperation("Student VIEW tasks (SHOULD FAIL)", () -> 
            taskService.getWorkerTasks(student, 6));
        
        // Test update status
        testOperation("Worker UPDATE own task status", () -> 
            taskService.updateTaskStatus(worker1, 1, "in_progress"));
        testOperation("Worker UPDATE other's task (SHOULD FAIL)", () -> 
            taskService.updateTaskStatus(worker1, 2, "completed"));
    }
    
    /**
     * Test classroom operations with different roles
     */
    public void testClassroomOperations() {
        System.out.println("\n========== TESTING CLASSROOM OPERATIONS ==========\n");
        
        User admin = createTestUser(1, "Admin User", "Administrateur");
        User manager = createTestUser(2, "Manager User", "Gestionnaire");
        User worker = createTestUser(6, "Worker User", "Travailleur");
        User teacher = createTestUser(3, "Teacher User", "Enseignant");
        User student = createTestUser(4, "Student User", "Etudiant");
        
        // Test view (everyone can view)
        testOperation("Student VIEW classrooms", () -> 
            classroomService.getAllClassrooms(student));
        
        // Test create (Admin/Manager/Worker)
        Classroom newRoom = new Classroom();
        newRoom.setName("Test Room");
        newRoom.setBuilding("Building X");
        newRoom.setCapacity(25);
        
        testOperation("Admin CREATE classroom", () -> 
            classroomService.createClassroom(admin, newRoom));
        testOperation("Manager CREATE classroom", () -> 
            classroomService.createClassroom(manager, newRoom));
        testOperation("Worker CREATE classroom", () -> 
            classroomService.createClassroom(worker, newRoom));
        testOperation("Teacher CREATE classroom (SHOULD FAIL)", () -> 
            classroomService.createClassroom(teacher, newRoom));
        
        // Test update status (Admin/Manager/Worker)
        testOperation("Worker UPDATE classroom status", () -> 
            classroomService.updateClassroomStatus(worker, 1, "maintenance"));
        testOperation("Student UPDATE classroom (SHOULD FAIL)", () -> 
            classroomService.updateClassroomStatus(student, 1, "available"));
    }
    
    /**
     * Test announcement operations with different roles
     */
    public void testAnnouncementOperations() {
        System.out.println("\n========== TESTING ANNOUNCEMENT OPERATIONS ==========\n");
        
        User admin = createTestUser(1, "Admin User", "Administrateur");
        User manager = createTestUser(2, "Manager User", "Gestionnaire");
        User teacher = createTestUser(3, "Teacher User", "Enseignant");
        User student = createTestUser(4, "Student User", "Etudiant");
        User worker = createTestUser(6, "Worker User", "Travailleur");
        
        // Test view (everyone can view)
        testOperation("Student VIEW announcements", () -> 
            announcementService.getMyAnnouncements(student));
        
        // Test create (Admin/Manager/Teacher)
        Announcement ann = new Announcement();
        ann.setTitle("Test Announcement");
        ann.setContent("This is a test");
        ann.setTargetAudience("all");
        
        testOperation("Admin CREATE announcement", () -> 
            announcementService.createAnnouncement(admin, ann));
        testOperation("Manager CREATE announcement", () -> 
            announcementService.createAnnouncement(manager, ann));
        testOperation("Teacher CREATE announcement", () -> 
            announcementService.createAnnouncement(teacher, ann));
        testOperation("Student CREATE announcement (SHOULD FAIL)", () -> 
            announcementService.createAnnouncement(student, ann));
        testOperation("Worker CREATE announcement (SHOULD FAIL)", () -> 
            announcementService.createAnnouncement(worker, ann));
        
        // Test delete (only author or admin)
        testOperation("Admin DELETE any announcement", () -> 
            announcementService.deleteAnnouncement(admin, 1, 3));
        testOperation("Teacher DELETE own announcement", () -> 
            announcementService.deleteAnnouncement(teacher, 1, 3));
        testOperation("Teacher DELETE other's announcement (SHOULD FAIL)", () -> 
            announcementService.deleteAnnouncement(teacher, 1, 2));
    }
    
    /**
     * Run all tests
     */
    public void runAllTests() {
        System.out.println("\n");
        System.out.println("╔════════════════════════════════════════════════════════╗");
        System.out.println("║  ROLE-BASED ACCESS CONTROL (RBAC) TEST SUITE          ║");
        System.out.println("║  Testing CRUD operations with different permissions   ║");
        System.out.println("╚════════════════════════════════════════════════════════╝");
        
        testDepartmentOperations();
        testCourseOperations();
        testEnrollmentOperations();
        testTaskOperations();
        testClassroomOperations();
        testAnnouncementOperations();
        
        System.out.println("\n");
        System.out.println("╔════════════════════════════════════════════════════════╗");
        System.out.println("║  TEST SUITE COMPLETED                                  ║");
        System.out.println("╚════════════════════════════════════════════════════════╝");
        System.out.println("\n");
    }
    
    // Helper methods
    
    private User createTestUser(int id, String name, String role) {
        return new User(id, name, "test@example.com", "password", role, "approved");
    }
    
    private void testOperation(String description, TestFunction test) {
        try {
            Object result = test.execute();
            System.out.println("✅ " + description + " - SUCCESS");
            if (result != null && result instanceof Boolean && !(Boolean) result) {
                System.out.println("   ⚠️  Operation returned false");
            }
        } catch (UnauthorizedException e) {
            System.out.println("❌ " + description + " - BLOCKED: " + e.getMessage());
        } catch (IllegalArgumentException e) {
            System.out.println("⚠️  " + description + " - VALIDATION ERROR: " + e.getMessage());
        } catch (Exception e) {
            System.out.println("💥 " + description + " - ERROR: " + e.getMessage());
        }
    }
    
    @FunctionalInterface
    interface TestFunction {
        Object execute() throws Exception;
    }
    
    /**
     * Main method to run tests
     */
    public static void main(String[] args) {
        ServiceTester tester = new ServiceTester();
        tester.runAllTests();
    }
}
