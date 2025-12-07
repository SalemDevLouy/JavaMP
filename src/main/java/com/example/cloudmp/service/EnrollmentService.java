package com.example.cloudmp.service;

import com.example.cloudmp.model.Enrollment;
import com.example.cloudmp.model.User;
import com.example.cloudmp.model.Course;
import com.example.cloudmp.repository.EnrollmentRepository;
import com.example.cloudmp.repository.CourseRepository;
import com.example.cloudmp.service.PermissionService.UnauthorizedException;

import java.util.List;

/**
 * EnrollmentService - Business logic for enrollment management with authorization
 */
public class EnrollmentService {
    private final EnrollmentRepository enrollmentRepository;
    private final CourseRepository courseRepository;
    
    public EnrollmentService() {
        this.enrollmentRepository = new EnrollmentRepository();
        this.courseRepository = new CourseRepository();
    }
    
    /**
     * Get enrollments for a student
     * Students can view their own, Teachers/Admin/Manager can view all
     */
    public List<Enrollment> getStudentEnrollments(User currentUser, int studentId) throws UnauthorizedException {
        // Students can only view their own enrollments
        if (PermissionService.isStudent(currentUser) && currentUser.getId() != studentId) {
            throw new UnauthorizedException("You can only view your own enrollments");
        }
        
        PermissionService.requirePermission(
            PermissionService.canViewGrades(currentUser),
            "view enrollments"
        );
        
        return enrollmentRepository.getEnrollmentsByStudent(studentId);
    }
    
    /**
     * Get my enrollments (for current student)
     */
    public List<Enrollment> getMyEnrollments(User currentUser) throws UnauthorizedException {
        if (!PermissionService.isStudent(currentUser)) {
            throw new UnauthorizedException("Only students can view their enrollments");
        }
        return enrollmentRepository.getEnrollmentsByStudent(currentUser.getId());
    }
    
    /**
     * Get enrollments for a course
     * Teachers can view their course enrollments, Admin/Manager can view all
     */
    public List<Enrollment> getCourseEnrollments(User currentUser, int courseId) throws UnauthorizedException {
        // Teachers can only view enrollments for their courses
        if (PermissionService.isTeacher(currentUser)) {
            Course course = courseRepository.getCourseById(courseId);
            if (course == null || !course.getTeacherId().equals(currentUser.getId())) {
                throw new UnauthorizedException("You can only view enrollments for your courses");
            }
        }
        
        PermissionService.requirePermission(
            PermissionService.canViewCourseEnrollments(currentUser),
            "view course enrollments"
        );
        
        return enrollmentRepository.getEnrollmentsByCourse(courseId);
    }
    
    /**
     * Enroll student in course
     * Students can enroll themselves, Admin/Manager can enroll anyone
     */
    public boolean enrollStudent(User currentUser, int studentId, int courseId) throws UnauthorizedException {
        // Students can only enroll themselves
        if (PermissionService.isStudent(currentUser)) {
            if (currentUser.getId() != studentId) {
                throw new UnauthorizedException("You can only enroll yourself");
            }
        } else {
            PermissionService.requirePermission(
                PermissionService.canManageEnrollments(currentUser),
                "enroll students"
            );
        }
        
        // Check if course exists and has capacity
        Course course = courseRepository.getCourseById(courseId);
        if (course == null) {
            throw new IllegalArgumentException("Course not found");
        }
        
        if (course.getCurrentStudents() >= course.getMaxStudents()) {
            throw new IllegalArgumentException("Course is full");
        }
        
        // Check if already enrolled
        Enrollment existing = enrollmentRepository.getEnrollment(studentId, courseId);
        if (existing != null && "active".equals(existing.getStatus())) {
            throw new IllegalArgumentException("Already enrolled in this course");
        }
        
        return enrollmentRepository.enrollStudent(studentId, courseId);
    }
    
    /**
     * Drop enrollment
     * Students can drop their own, Admin/Manager can drop anyone
     */
    public boolean dropEnrollment(User currentUser, int enrollmentId, int courseId) throws UnauthorizedException {
        Enrollment enrollment = enrollmentRepository.getEnrollmentsByCourse(courseId)
            .stream()
            .filter(e -> e.getId().equals(enrollmentId))
            .findFirst()
            .orElse(null);
        
        if (enrollment == null) {
            throw new IllegalArgumentException("Enrollment not found");
        }
        
        // Students can only drop their own enrollments
        if (PermissionService.isStudent(currentUser)) {
            if (!enrollment.getStudentId().equals(currentUser.getId())) {
                throw new UnauthorizedException("You can only drop your own enrollments");
            }
        } else {
            PermissionService.requirePermission(
                PermissionService.canManageEnrollments(currentUser),
                "drop enrollments"
            );
        }
        
        return enrollmentRepository.dropEnrollment(enrollmentId, courseId);
    }
    
    /**
     * Update grade
     * Teachers can grade their courses, Admin/Manager can grade all
     */
    public boolean updateGrade(User currentUser, int enrollmentId, int courseId, double grade) throws UnauthorizedException {
        // Teachers can only grade their courses
        if (PermissionService.isTeacher(currentUser)) {
            Course course = courseRepository.getCourseById(courseId);
            if (course == null || !course.getTeacherId().equals(currentUser.getId())) {
                throw new UnauthorizedException("You can only grade your courses");
            }
        }
        
        PermissionService.requirePermission(
            PermissionService.canEnterGrades(currentUser),
            "update grades"
        );
        
        // Validate grade
        if (grade < 0 || grade > 20) {
            throw new IllegalArgumentException("Grade must be between 0 and 20");
        }
        
        return enrollmentRepository.updateGrade(enrollmentId, grade);
    }
    
    /**
     * Update enrollment status (Admin/Manager only)
     */
    public boolean updateEnrollmentStatus(User currentUser, int enrollmentId, String status) throws UnauthorizedException {
        PermissionService.requirePermission(
            PermissionService.canManageEnrollments(currentUser),
            "update enrollment status"
        );
        
        return enrollmentRepository.updateEnrollmentStatus(enrollmentId, status);
    }
}
