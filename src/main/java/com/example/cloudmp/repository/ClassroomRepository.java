package com.example.cloudmp.repository;

import com.example.cloudmp.repo.DBConnection;
import com.example.cloudmp.model.Classroom;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Repository for Classroom database operations
 */
public class ClassroomRepository {
    
    public List<Classroom> getAllClassrooms() {
        List<Classroom> classrooms = new ArrayList<>();
        String sql = "SELECT * FROM classrooms ORDER BY building, name";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            
            while (rs.next()) {
                classrooms.add(mapResultSetToClassroom(rs));
            }
        } catch (SQLException e) {
            System.err.println("Error getting classrooms: " + e.getMessage());
        }
        
        return classrooms;
    }
    
    public List<Classroom> getAvailableClassrooms() {
        List<Classroom> classrooms = new ArrayList<>();
        String sql = "SELECT * FROM classrooms WHERE status = 'available' ORDER BY building, name";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            
            while (rs.next()) {
                classrooms.add(mapResultSetToClassroom(rs));
            }
        } catch (SQLException e) {
            System.err.println("Error getting available classrooms: " + e.getMessage());
        }
        
        return classrooms;
    }
    
    public Classroom getClassroomById(int id) {
        String sql = "SELECT * FROM classrooms WHERE id = ?";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, id);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                return mapResultSetToClassroom(rs);
            }
        } catch (SQLException e) {
            System.err.println("Error getting classroom: " + e.getMessage());
        }
        
        return null;
    }
    
    public boolean createClassroom(Classroom classroom) {
        String sql = "INSERT INTO classrooms (name, building, capacity, equipments, status) " +
                    "VALUES (?, ?, ?, ?, 'available')";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, classroom.getName());
            stmt.setString(2, classroom.getBuilding());
            stmt.setInt(3, classroom.getCapacity());
            stmt.setString(4, classroom.getEquipments());
            
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error creating classroom: " + e.getMessage());
            return false;
        }
    }
    
    public boolean updateClassroom(Classroom classroom) {
        String sql = "UPDATE classrooms SET name = ?, building = ?, capacity = ?, equipments = ?, status = ? WHERE id = ?";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, classroom.getName());
            stmt.setString(2, classroom.getBuilding());
            stmt.setInt(3, classroom.getCapacity());
            stmt.setString(4, classroom.getEquipments());
            stmt.setString(5, classroom.getStatus());
            stmt.setInt(6, classroom.getId());
            
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error updating classroom: " + e.getMessage());
            return false;
        }
    }
    
    public boolean updateClassroomStatus(int id, String status) {
        String sql = "UPDATE classrooms SET status = ? WHERE id = ?";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, status);
            stmt.setInt(2, id);
            
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error updating classroom status: " + e.getMessage());
            return false;
        }
    }
    
    public boolean deleteClassroom(int id) {
        String sql = "DELETE FROM classrooms WHERE id = ?";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, id);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error deleting classroom: " + e.getMessage());
            return false;
        }
    }
    
    private Classroom mapResultSetToClassroom(ResultSet rs) throws SQLException {
        Classroom classroom = new Classroom();
        classroom.setId(rs.getInt("id"));
        classroom.setName(rs.getString("name"));
        classroom.setBuilding(rs.getString("building"));
        classroom.setCapacity(rs.getInt("capacity"));
        classroom.setEquipments(rs.getString("equipments"));
        classroom.setStatus(rs.getString("status"));
        return classroom;
    }
}
