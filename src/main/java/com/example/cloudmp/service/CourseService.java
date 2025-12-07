package com.example.cloudmp.service;

import com.example.cloudmp.model.Course;
import com.example.cloudmp.model.User;
import com.example.cloudmp.repository.CourseRepository;
import com.example.cloudmp.service.PermissionService.UnauthorizedException;

import java.util.List;

/**
 * CourseService - Business logic for course management with authorization
 */
public class CourseService {
    private final CourseRepository repository;
    
    public CourseService() {
        this.repository = new CourseRepository();
    }
    
    /**
     * Get all courses (everyone can view)
     */
    public List<Course> getAllCourses(User currentUser) throws UnauthorizedException {
        PermissionService.requirePermission(
            PermissionService.canViewCourses(currentUser),
            "view courses"
        );
        return repository.getAllCourses();
    }
    
    /**
     * Get courses by department (everyone can view)
     */
    public List<Course> getCoursesByDepartment(User currentUser, int departmentId) throws UnauthorizedException {
        PermissionService.requirePermission(
            PermissionService.canViewCourses(currentUser),
            "view courses"
        );
        return repository.getCoursesByDepartment(departmentId);
    }
    
    /**
     * Get courses by teacher (everyone can view)
     */
    public List<Course> getCoursesByTeacher(User currentUser, int teacherId) throws UnauthorizedException {
        PermissionService.requirePermission(
            PermissionService.canViewCourses(currentUser),
            "view courses"
        );
        return repository.getCoursesByTeacher(teacherId);
    }
    
    /**
     * Get my courses as teacher
     */
    public List<Course> getMyCourses(User currentUser) throws UnauthorizedException {
        if (!PermissionService.isTeacher(currentUser)) {
            throw new UnauthorizedException("Only teachers can view their courses");
        }
        return repository.getCoursesByTeacher(currentUser.getId());
    }
    
    /**
     * Create course (only Admin and Manager)
     */
    public boolean createCourse(User currentUser, Course course) throws UnauthorizedException {
        PermissionService.requirePermission(
            PermissionService.canManageCourses(currentUser),
            "create courses"
        );
        
        // Validate
        if (course.getName() == null || course.getName().trim().isEmpty()) {
            throw new IllegalArgumentException("Course name is required");
        }
        if (course.getCode() == null || course.getCode().trim().isEmpty()) {
            throw new IllegalArgumentException("Course code is required");
        }
        if (course.getDepartmentId() == null) {
            throw new IllegalArgumentException("Department is required");
        }
        
        return repository.createCourse(course);
    }
    
    /**
     * Update course (only Admin and Manager)
     */
    public boolean updateCourse(User currentUser, Course course) throws UnauthorizedException {
        PermissionService.requirePermission(
            PermissionService.canManageCourses(currentUser),
            "update courses"
        );
        
        if (course.getId() == null) {
            throw new IllegalArgumentException("Course ID is required");
        }
        
        return repository.updateCourse(course);
    }
    
    /**
     * Delete course (only Admin and Manager)
     */
    public boolean deleteCourse(User currentUser, int id) throws UnauthorizedException {
        PermissionService.requirePermission(
            PermissionService.canManageCourses(currentUser),
            "delete courses"
        );
        return repository.deleteCourse(id);
    }
    
    /**
     * Assign teacher to course (only Admin and Manager)
     */
    public boolean assignTeacher(User currentUser, int courseId, int teacherId) throws UnauthorizedException {
        PermissionService.requirePermission(
            PermissionService.canAssignTeachers(currentUser),
            "assign teachers to courses"
        );
        
        Course course = repository.getCourseById(courseId);
        if (course == null) {
            throw new IllegalArgumentException("Course not found");
        }
        
        course.setTeacherId(teacherId);
        return repository.updateCourse(course);
    }
}
