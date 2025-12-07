package com.example.cloudmp.repository;

import com.example.cloudmp.repo.DBConnection;
import com.example.cloudmp.model.Department;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Repository for Department database operations
 */
public class DepartmentRepository {
    
    public List<Department> getAllDepartments() {
        List<Department> departments = new ArrayList<>();
        String sql = "SELECT d.*, u.nom AS manager_name " +
                    "FROM departments d " +
                    "LEFT JOIN users u ON d.manager_id = u.id " +
                    "ORDER BY d.code";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            
            while (rs.next()) {
                Department dept = new Department();
                dept.setId(rs.getInt("id"));
                dept.setName(rs.getString("name"));
                dept.setCode(rs.getString("code"));
                dept.setManagerId((Integer) rs.getObject("manager_id"));
                dept.setManagerName(rs.getString("manager_name"));
                dept.setDescription(rs.getString("description"));
                departments.add(dept);
            }
        } catch (SQLException e) {
            System.err.println("Error getting departments: " + e.getMessage());
        }
        
        return departments;
    }
    
    public Department getDepartmentById(int id) {
        String sql = "SELECT d.*, u.nom AS manager_name " +
                    "FROM departments d " +
                    "LEFT JOIN users u ON d.manager_id = u.id " +
                    "WHERE d.id = ?";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, id);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                Department dept = new Department();
                dept.setId(rs.getInt("id"));
                dept.setName(rs.getString("name"));
                dept.setCode(rs.getString("code"));
                dept.setManagerId((Integer) rs.getObject("manager_id"));
                dept.setManagerName(rs.getString("manager_name"));
                dept.setDescription(rs.getString("description"));
                return dept;
            }
        } catch (SQLException e) {
            System.err.println("Error getting department: " + e.getMessage());
        }
        
        return null;
    }
    
    public boolean createDepartment(Department dept) {
        String sql = "INSERT INTO departments (name, code, manager_id, description) VALUES (?, ?, ?, ?)";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, dept.getName());
            stmt.setString(2, dept.getCode());
            if (dept.getManagerId() != null) {
                stmt.setInt(3, dept.getManagerId());
            } else {
                stmt.setNull(3, Types.INTEGER);
            }
            stmt.setString(4, dept.getDescription());
            
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error creating department: " + e.getMessage());
            return false;
        }
    }
    
    public boolean updateDepartment(Department dept) {
        String sql = "UPDATE departments SET name = ?, code = ?, manager_id = ?, description = ? WHERE id = ?";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, dept.getName());
            stmt.setString(2, dept.getCode());
            if (dept.getManagerId() != null) {
                stmt.setInt(3, dept.getManagerId());
            } else {
                stmt.setNull(3, Types.INTEGER);
            }
            stmt.setString(4, dept.getDescription());
            stmt.setInt(5, dept.getId());
            
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error updating department: " + e.getMessage());
            return false;
        }
    }
    
    public boolean deleteDepartment(int id) {
        String sql = "DELETE FROM departments WHERE id = ?";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, id);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error deleting department: " + e.getMessage());
            return false;
        }
    }
}
