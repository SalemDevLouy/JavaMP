package com.example.cloudmp.repository;

import com.example.cloudmp.repo.DBConnection;
import com.example.cloudmp.model.Task;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Repository for Task database operations
 */
public class TaskRepository {
    
    public List<Task> getTasksByWorker(int workerId) {
        List<Task> tasks = new ArrayList<>();
        String sql = "SELECT t.*, u.nom AS worker_name " +
                    "FROM tasks t " +
                    "JOIN users u ON t.worker_id = u.id " +
                    "WHERE t.worker_id = ? " +
                    "ORDER BY " +
                    "  CASE t.priority " +
                    "    WHEN 'high' THEN 1 " +
                    "    WHEN 'medium' THEN 2 " +
                    "    WHEN 'low' THEN 3 " +
                    "  END, t.assigned_date DESC";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, workerId);
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                tasks.add(mapResultSetToTask(rs));
            }
        } catch (SQLException e) {
            System.err.println("Error getting tasks by worker: " + e.getMessage());
        }
        
        return tasks;
    }
    
    public List<Task> getAllTasks() {
        List<Task> tasks = new ArrayList<>();
        String sql = "SELECT t.*, u.nom AS worker_name " +
                    "FROM tasks t " +
                    "JOIN users u ON t.worker_id = u.id " +
                    "ORDER BY " +
                    "  CASE t.priority " +
                    "    WHEN 'high' THEN 1 " +
                    "    WHEN 'medium' THEN 2 " +
                    "    WHEN 'low' THEN 3 " +
                    "  END, t.assigned_date DESC";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            
            while (rs.next()) {
                tasks.add(mapResultSetToTask(rs));
            }
        } catch (SQLException e) {
            System.err.println("Error getting all tasks: " + e.getMessage());
        }
        
        return tasks;
    }
    
    public Task getTaskById(int id) {
        String sql = "SELECT t.*, u.nom AS worker_name " +
                    "FROM tasks t " +
                    "JOIN users u ON t.worker_id = u.id " +
                    "WHERE t.id = ?";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, id);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                return mapResultSetToTask(rs);
            }
        } catch (SQLException e) {
            System.err.println("Error getting task: " + e.getMessage());
        }
        
        return null;
    }
    
    public boolean createTask(Task task) {
        String sql = "INSERT INTO tasks (worker_id, title, description, priority, status, assigned_date) " +
                    "VALUES (?, ?, ?, ?, 'pending', CURRENT_DATE)";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, task.getWorkerId());
            stmt.setString(2, task.getTitle());
            stmt.setString(3, task.getDescription());
            stmt.setString(4, task.getPriority());
            
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error creating task: " + e.getMessage());
            return false;
        }
    }
    
    public boolean updateTaskStatus(int taskId, String status) {
        String sql = "UPDATE tasks SET status = ?, " +
                    "completed_date = CASE WHEN ? = 'completed' THEN CURRENT_DATE ELSE NULL END " +
                    "WHERE id = ?";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, status);
            stmt.setString(2, status);
            stmt.setInt(3, taskId);
            
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error updating task status: " + e.getMessage());
            return false;
        }
    }
    
    public boolean deleteTask(int id) {
        String sql = "DELETE FROM tasks WHERE id = ?";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, id);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error deleting task: " + e.getMessage());
            return false;
        }
    }
    
    private Task mapResultSetToTask(ResultSet rs) throws SQLException {
        Task task = new Task();
        task.setId(rs.getInt("id"));
        task.setWorkerId(rs.getInt("worker_id"));
        task.setWorkerName(rs.getString("worker_name"));
        task.setTitle(rs.getString("title"));
        task.setDescription(rs.getString("description"));
        task.setPriority(rs.getString("priority"));
        task.setStatus(rs.getString("status"));
        task.setAssignedDate(rs.getString("assigned_date"));
        task.setCompletedDate(rs.getString("completed_date"));
        return task;
    }
}
