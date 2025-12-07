package com.example.cloudmp.service;

import com.example.cloudmp.model.Task;
import com.example.cloudmp.model.User;
import com.example.cloudmp.repository.TaskRepository;
import com.example.cloudmp.service.PermissionService.UnauthorizedException;

import java.util.List;

/**
 * TaskService - Business logic for task management with authorization
 */
public class TaskService {
    private final TaskRepository repository;
    
    public TaskService() {
        this.repository = new TaskRepository();
    }
    
    /**
     * Get all tasks (Admin/Manager only)
     */
    public List<Task> getAllTasks(User currentUser) throws UnauthorizedException {
        if (!PermissionService.isAdmin(currentUser) && !PermissionService.isManager(currentUser)) {
            throw new UnauthorizedException("Only Admin and Manager can view all tasks");
        }
        return repository.getAllTasks();
    }
    
    /**
     * Get tasks for a specific worker
     * Workers can view their own, Admin/Manager can view all
     */
    public List<Task> getWorkerTasks(User currentUser, int workerId) throws UnauthorizedException {
        // Workers can only view their own tasks
        if (PermissionService.isWorker(currentUser) && currentUser.getId() != workerId) {
            throw new UnauthorizedException("You can only view your own tasks");
        }
        
        PermissionService.requirePermission(
            PermissionService.canViewTasks(currentUser),
            "view tasks"
        );
        
        return repository.getTasksByWorker(workerId);
    }
    
    /**
     * Get my tasks (for current worker)
     */
    public List<Task> getMyTasks(User currentUser) throws UnauthorizedException {
        if (!PermissionService.isWorker(currentUser)) {
            throw new UnauthorizedException("Only workers can view their tasks");
        }
        return repository.getTasksByWorker(currentUser.getId());
    }
    
    /**
     * Create task (Admin/Manager only)
     */
    public boolean createTask(User currentUser, Task task) throws UnauthorizedException {
        PermissionService.requirePermission(
            PermissionService.canCreateTasks(currentUser),
            "create tasks"
        );
        
        // Validate
        if (task.getWorkerId() == null) {
            throw new IllegalArgumentException("Worker ID is required");
        }
        if (task.getTitle() == null || task.getTitle().trim().isEmpty()) {
            throw new IllegalArgumentException("Task title is required");
        }
        if (task.getPriority() == null || task.getPriority().trim().isEmpty()) {
            task.setPriority("medium");
        }
        
        return repository.createTask(task);
    }
    
    /**
     * Update task status
     * Workers can update their tasks, Admin/Manager can update all
     */
    public boolean updateTaskStatus(User currentUser, int taskId, String status) throws UnauthorizedException {
        Task task = repository.getTaskById(taskId);
        if (task == null) {
            throw new IllegalArgumentException("Task not found");
        }
        
        // Workers can only update their own tasks
        if (PermissionService.isWorker(currentUser)) {
            if (!task.getWorkerId().equals(currentUser.getId())) {
                throw new UnauthorizedException("You can only update your own tasks");
            }
        }
        
        PermissionService.requirePermission(
            PermissionService.canUpdateTaskStatus(currentUser),
            "update task status"
        );
        
        // Validate status
        if (!status.matches("pending|in_progress|completed")) {
            throw new IllegalArgumentException("Invalid status. Must be: pending, in_progress, or completed");
        }
        
        return repository.updateTaskStatus(taskId, status);
    }
    
    /**
     * Delete task (Admin/Manager only)
     */
    public boolean deleteTask(User currentUser, int id) throws UnauthorizedException {
        PermissionService.requirePermission(
            PermissionService.canCreateTasks(currentUser),
            "delete tasks"
        );
        return repository.deleteTask(id);
    }
}
