package com.example.cloudmp.service;

import com.example.cloudmp.model.Classroom;
import com.example.cloudmp.model.User;
import com.example.cloudmp.repository.ClassroomRepository;
import com.example.cloudmp.service.PermissionService.UnauthorizedException;

import java.util.List;

/**
 * ClassroomService - Business logic for classroom management with authorization
 */
public class ClassroomService {
    private final ClassroomRepository repository;
    
    public ClassroomService() {
        this.repository = new ClassroomRepository();
    }
    
    /**
     * Get all classrooms (everyone can view)
     */
    public List<Classroom> getAllClassrooms(User currentUser) throws UnauthorizedException {
        PermissionService.requirePermission(
            PermissionService.canViewClassrooms(currentUser),
            "view classrooms"
        );
        return repository.getAllClassrooms();
    }
    
    /**
     * Get available classrooms (everyone can view)
     */
    public List<Classroom> getAvailableClassrooms(User currentUser) throws UnauthorizedException {
        PermissionService.requirePermission(
            PermissionService.canViewClassrooms(currentUser),
            "view classrooms"
        );
        return repository.getAvailableClassrooms();
    }
    
    /**
     * Get classroom by ID (everyone can view)
     */
    public Classroom getClassroomById(User currentUser, int id) throws UnauthorizedException {
        PermissionService.requirePermission(
            PermissionService.canViewClassrooms(currentUser),
            "view classrooms"
        );
        return repository.getClassroomById(id);
    }
    
    /**
     * Create classroom (Admin/Manager/Worker)
     */
    public boolean createClassroom(User currentUser, Classroom classroom) throws UnauthorizedException {
        PermissionService.requirePermission(
            PermissionService.canManageClassrooms(currentUser),
            "create classrooms"
        );
        
        // Validate
        if (classroom.getName() == null || classroom.getName().trim().isEmpty()) {
            throw new IllegalArgumentException("Classroom name is required");
        }
        if (classroom.getBuilding() == null || classroom.getBuilding().trim().isEmpty()) {
            throw new IllegalArgumentException("Building is required");
        }
        if (classroom.getCapacity() == null || classroom.getCapacity() <= 0) {
            throw new IllegalArgumentException("Valid capacity is required");
        }
        
        return repository.createClassroom(classroom);
    }
    
    /**
     * Update classroom (Admin/Manager/Worker)
     */
    public boolean updateClassroom(User currentUser, Classroom classroom) throws UnauthorizedException {
        PermissionService.requirePermission(
            PermissionService.canManageClassrooms(currentUser),
            "update classrooms"
        );
        
        if (classroom.getId() == null) {
            throw new IllegalArgumentException("Classroom ID is required");
        }
        
        return repository.updateClassroom(classroom);
    }
    
    /**
     * Update classroom status (Admin/Manager/Worker)
     * Useful for marking classrooms for maintenance
     */
    public boolean updateClassroomStatus(User currentUser, int id, String status) throws UnauthorizedException {
        PermissionService.requirePermission(
            PermissionService.canManageClassrooms(currentUser),
            "update classroom status"
        );
        
        // Validate status
        if (!status.matches("available|occupied|maintenance")) {
            throw new IllegalArgumentException("Invalid status. Must be: available, occupied, or maintenance");
        }
        
        return repository.updateClassroomStatus(id, status);
    }
    
    /**
     * Delete classroom (Admin/Manager only)
     */
    public boolean deleteClassroom(User currentUser, int id) throws UnauthorizedException {
        if (!PermissionService.isAdmin(currentUser) && !PermissionService.isManager(currentUser)) {
            throw new UnauthorizedException("Only Admin and Manager can delete classrooms");
        }
        return repository.deleteClassroom(id);
    }
}
