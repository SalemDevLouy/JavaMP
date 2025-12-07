package com.example.cloudmp.service;

import com.example.cloudmp.model.User;

/**
 * PermissionService - Centralized authorization and permission checks
 */
public class PermissionService {
    
    // Role constants
    public static final String ROLE_ADMIN = "Administrateur";
    public static final String ROLE_MANAGER = "Gestionnaire";
    public static final String ROLE_TEACHER = "Enseignant";
    public static final String ROLE_STUDENT = "Etudiant";
    public static final String ROLE_WORKER = "Travailleur";
    
    /**
     * Check if user is admin
     */
    public static boolean isAdmin(User user) {
        return user != null && ROLE_ADMIN.equals(user.getRole());
    }
    
    /**
     * Check if user is manager
     */
    public static boolean isManager(User user) {
        return user != null && ROLE_MANAGER.equals(user.getRole());
    }
    
    /**
     * Check if user is teacher
     */
    public static boolean isTeacher(User user) {
        return user != null && ROLE_TEACHER.equals(user.getRole());
    }
    
    /**
     * Check if user is student
     */
    public static boolean isStudent(User user) {
        return user != null && ROLE_STUDENT.equals(user.getRole());
    }
    
    /**
     * Check if user is worker
     */
    public static boolean isWorker(User user) {
        return user != null && ROLE_WORKER.equals(user.getRole());
    }
    
    // ============ DEPARTMENT PERMISSIONS ============
    
    /**
     * Can user create/edit/delete departments?
     * Only Admin and Manager can manage departments
     */
    public static boolean canManageDepartments(User user) {
        return isAdmin(user) || isManager(user);
    }
    
    /**
     * Can user view departments?
     * Everyone can view
     */
    public static boolean canViewDepartments(User user) {
        return user != null;
    }
    
    // ============ COURSE PERMISSIONS ============
    
    /**
     * Can user create/edit/delete courses?
     * Only Admin and Manager can manage courses
     */
    public static boolean canManageCourses(User user) {
        return isAdmin(user) || isManager(user);
    }
    
    /**
     * Can user view courses?
     * Everyone can view
     */
    public static boolean canViewCourses(User user) {
        return user != null;
    }
    
    /**
     * Can user assign teachers to courses?
     * Only Admin and Manager
     */
    public static boolean canAssignTeachers(User user) {
        return isAdmin(user) || isManager(user);
    }
    
    // ============ ENROLLMENT PERMISSIONS ============
    
    /**
     * Can user enroll in courses?
     * Only students can enroll themselves
     */
    public static boolean canEnrollInCourses(User user) {
        return isStudent(user);
    }
    
    /**
     * Can user view enrollments for a course?
     * Teachers can view their course enrollments, Admin and Manager can view all
     */
    public static boolean canViewCourseEnrollments(User user) {
        return isAdmin(user) || isManager(user) || isTeacher(user);
    }
    
    /**
     * Can user manage enrollments (add/remove students)?
     * Only Admin and Manager
     */
    public static boolean canManageEnrollments(User user) {
        return isAdmin(user) || isManager(user);
    }
    
    // ============ GRADE PERMISSIONS ============
    
    /**
     * Can user enter/update grades?
     * Teachers can grade their courses, Admin and Manager can grade all
     */
    public static boolean canEnterGrades(User user) {
        return isAdmin(user) || isManager(user) || isTeacher(user);
    }
    
    /**
     * Can user view grades?
     * Students can view their own, Teachers can view their course grades, Admin/Manager can view all
     */
    public static boolean canViewGrades(User user) {
        return user != null;
    }
    
    // ============ ATTENDANCE PERMISSIONS ============
    
    /**
     * Can user mark attendance?
     * Teachers can mark for their courses, Admin and Manager can mark all
     */
    public static boolean canMarkAttendance(User user) {
        return isAdmin(user) || isManager(user) || isTeacher(user);
    }
    
    /**
     * Can user view attendance?
     * Students view their own, Teachers view their courses, Admin/Manager view all
     */
    public static boolean canViewAttendance(User user) {
        return user != null;
    }
    
    // ============ CLASSROOM PERMISSIONS ============
    
    /**
     * Can user manage classrooms?
     * Admin, Manager, and Worker can manage
     */
    public static boolean canManageClassrooms(User user) {
        return isAdmin(user) || isManager(user) || isWorker(user);
    }
    
    /**
     * Can user view classrooms?
     * Everyone can view
     */
    public static boolean canViewClassrooms(User user) {
        return user != null;
    }
    
    // ============ TASK PERMISSIONS ============
    
    /**
     * Can user create/assign tasks?
     * Admin and Manager can create tasks
     */
    public static boolean canCreateTasks(User user) {
        return isAdmin(user) || isManager(user);
    }
    
    /**
     * Can user update task status?
     * Workers can update their assigned tasks, Admin/Manager can update all
     */
    public static boolean canUpdateTaskStatus(User user) {
        return isAdmin(user) || isManager(user) || isWorker(user);
    }
    
    /**
     * Can user view tasks?
     * Workers view their tasks, Admin/Manager view all
     */
    public static boolean canViewTasks(User user) {
        return isAdmin(user) || isManager(user) || isWorker(user);
    }
    
    // ============ ANNOUNCEMENT PERMISSIONS ============
    
    /**
     * Can user create announcements?
     * Admin, Manager, and Teachers can create announcements
     */
    public static boolean canCreateAnnouncements(User user) {
        return isAdmin(user) || isManager(user) || isTeacher(user);
    }
    
    /**
     * Can user view announcements?
     * Everyone can view
     */
    public static boolean canViewAnnouncements(User user) {
        return user != null;
    }
    
    /**
     * Can user delete announcements?
     * Only Admin and the announcement author
     */
    public static boolean canDeleteAnnouncement(User user, int authorId) {
        return isAdmin(user) || (user != null && user.getId() == authorId);
    }
    
    // ============ USER MANAGEMENT PERMISSIONS ============
    
    /**
     * Can user manage other users (CRUD)?
     * Only Admin
     */
    public static boolean canManageUsers(User user) {
        return isAdmin(user);
    }
    
    /**
     * Can user approve registration requests?
     * Only Admin
     */
    public static boolean canApproveUsers(User user) {
        return isAdmin(user);
    }
    
    // ============ SCHEDULE PERMISSIONS ============
    
    /**
     * Can user manage schedules?
     * Admin and Manager
     */
    public static boolean canManageSchedules(User user) {
        return isAdmin(user) || isManager(user);
    }
    
    /**
     * Can user view schedules?
     * Everyone can view
     */
    public static boolean canViewSchedules(User user) {
        return user != null;
    }
    
    /**
     * Generic authorization check - throws exception if not authorized
     */
    public static void requirePermission(boolean hasPermission, String action) throws UnauthorizedException {
        if (!hasPermission) {
            throw new UnauthorizedException("You don't have permission to " + action);
        }
    }
    
    /**
     * Custom exception for unauthorized access
     */
    public static class UnauthorizedException extends Exception {
        public UnauthorizedException(String message) {
            super(message);
        }
    }
}
