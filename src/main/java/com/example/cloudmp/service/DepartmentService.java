package com.example.cloudmp.service;

import com.example.cloudmp.model.Department;
import com.example.cloudmp.model.User;
import com.example.cloudmp.repository.DepartmentRepository;
import com.example.cloudmp.service.PermissionService.UnauthorizedException;

import java.util.List;

/**
 * DepartmentService - Business logic for department management with authorization
 */
public class DepartmentService {
    private final DepartmentRepository repository;
    
    public DepartmentService() {
        this.repository = new DepartmentRepository();
    }
    
    /**
     * Get all departments (everyone can view)
     */
    public List<Department> getAllDepartments(User currentUser) throws UnauthorizedException {
        PermissionService.requirePermission(
            PermissionService.canViewDepartments(currentUser),
            "view departments"
        );
        return repository.getAllDepartments();
    }
    
    /**
     * Get department by ID (everyone can view)
     */
    public Department getDepartmentById(User currentUser, int id) throws UnauthorizedException {
        PermissionService.requirePermission(
            PermissionService.canViewDepartments(currentUser),
            "view departments"
        );
        return repository.getDepartmentById(id);
    }
    
    /**
     * Create department (only Admin and Manager)
     */
    public boolean createDepartment(User currentUser, Department department) throws UnauthorizedException {
        PermissionService.requirePermission(
            PermissionService.canManageDepartments(currentUser),
            "create departments"
        );
        
        // Validate
        if (department.getName() == null || department.getName().trim().isEmpty()) {
            throw new IllegalArgumentException("Department name is required");
        }
        if (department.getCode() == null || department.getCode().trim().isEmpty()) {
            throw new IllegalArgumentException("Department code is required");
        }
        
        return repository.createDepartment(department);
    }
    
    /**
     * Update department (only Admin and Manager)
     */
    public boolean updateDepartment(User currentUser, Department department) throws UnauthorizedException {
        PermissionService.requirePermission(
            PermissionService.canManageDepartments(currentUser),
            "update departments"
        );
        
        if (department.getId() == null) {
            throw new IllegalArgumentException("Department ID is required");
        }
        
        return repository.updateDepartment(department);
    }
    
    /**
     * Delete department (only Admin and Manager)
     */
    public boolean deleteDepartment(User currentUser, int id) throws UnauthorizedException {
        PermissionService.requirePermission(
            PermissionService.canManageDepartments(currentUser),
            "delete departments"
        );
        return repository.deleteDepartment(id);
    }
    
    /**
     * Assign manager to department (only Admin and Manager)
     */
    public boolean assignManager(User currentUser, int departmentId, int managerId) throws UnauthorizedException {
        PermissionService.requirePermission(
            PermissionService.canManageDepartments(currentUser),
            "assign managers"
        );
        
        Department dept = repository.getDepartmentById(departmentId);
        if (dept == null) {
            throw new IllegalArgumentException("Department not found");
        }
        
        dept.setManagerId(managerId);
        return repository.updateDepartment(dept);
    }
}
