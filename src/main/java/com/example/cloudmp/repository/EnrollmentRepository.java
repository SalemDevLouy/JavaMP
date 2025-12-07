package com.example.cloudmp.repository;

import com.example.cloudmp.repo.DBConnection;
import com.example.cloudmp.model.Enrollment;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Repository for Enrollment database operations
 */
public class EnrollmentRepository {
    
    public List<Enrollment> getEnrollmentsByStudent(int studentId) {
        List<Enrollment> enrollments = new ArrayList<>();
        String sql = "SELECT e.*, c.name AS course_name, c.code AS course_code, u.nom AS student_name " +
                    "FROM enrollments e " +
                    "JOIN courses c ON e.course_id = c.id " +
                    "JOIN users u ON e.student_id = u.id " +
                    "WHERE e.student_id = ? " +
                    "ORDER BY e.enrollment_date DESC";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, studentId);
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                enrollments.add(mapResultSetToEnrollment(rs));
            }
        } catch (SQLException e) {
            System.err.println("Error getting enrollments by student: " + e.getMessage());
        }
        
        return enrollments;
    }
    
    public List<Enrollment> getEnrollmentsByCourse(int courseId) {
        List<Enrollment> enrollments = new ArrayList<>();
        String sql = "SELECT e.*, c.name AS course_name, c.code AS course_code, u.nom AS student_name " +
                    "FROM enrollments e " +
                    "JOIN courses c ON e.course_id = c.id " +
                    "JOIN users u ON e.student_id = u.id " +
                    "WHERE e.course_id = ? " +
                    "ORDER BY u.nom";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, courseId);
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                enrollments.add(mapResultSetToEnrollment(rs));
            }
        } catch (SQLException e) {
            System.err.println("Error getting enrollments by course: " + e.getMessage());
        }
        
        return enrollments;
    }
    
    public Enrollment getEnrollment(int studentId, int courseId) {
        String sql = "SELECT e.*, c.name AS course_name, c.code AS course_code, u.nom AS student_name " +
                    "FROM enrollments e " +
                    "JOIN courses c ON e.course_id = c.id " +
                    "JOIN users u ON e.student_id = u.id " +
                    "WHERE e.student_id = ? AND e.course_id = ?";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, studentId);
            stmt.setInt(2, courseId);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                return mapResultSetToEnrollment(rs);
            }
        } catch (SQLException e) {
            System.err.println("Error getting enrollment: " + e.getMessage());
        }
        
        return null;
    }
    
    public boolean enrollStudent(int studentId, int courseId) {
        String sql = "INSERT INTO enrollments (student_id, course_id, enrollment_date, status) " +
                    "VALUES (?, ?, CURRENT_DATE, 'active')";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, studentId);
            stmt.setInt(2, courseId);
            
            boolean success = stmt.executeUpdate() > 0;
            
            // Update current_students count in courses table
            if (success) {
                String updateSql = "UPDATE courses SET current_students = current_students + 1 WHERE id = ?";
                try (PreparedStatement updateStmt = conn.prepareStatement(updateSql)) {
                    updateStmt.setInt(1, courseId);
                    updateStmt.executeUpdate();
                }
            }
            
            return success;
        } catch (SQLException e) {
            System.err.println("Error enrolling student: " + e.getMessage());
            return false;
        }
    }
    
    public boolean updateEnrollmentStatus(int enrollmentId, String status) {
        String sql = "UPDATE enrollments SET status = ? WHERE id = ?";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, status);
            stmt.setInt(2, enrollmentId);
            
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error updating enrollment status: " + e.getMessage());
            return false;
        }
    }
    
    public boolean updateGrade(int enrollmentId, double grade) {
        String sql = "UPDATE enrollments SET grade = ? WHERE id = ?";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setDouble(1, grade);
            stmt.setInt(2, enrollmentId);
            
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error updating grade: " + e.getMessage());
            return false;
        }
    }
    
    public boolean dropEnrollment(int enrollmentId, int courseId) {
        String sql = "UPDATE enrollments SET status = 'dropped' WHERE id = ?";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, enrollmentId);
            boolean success = stmt.executeUpdate() > 0;
            
            // Update current_students count in courses table
            if (success) {
                String updateSql = "UPDATE courses SET current_students = current_students - 1 WHERE id = ?";
                try (PreparedStatement updateStmt = conn.prepareStatement(updateSql)) {
                    updateStmt.setInt(1, courseId);
                    updateStmt.executeUpdate();
                }
            }
            
            return success;
        } catch (SQLException e) {
            System.err.println("Error dropping enrollment: " + e.getMessage());
            return false;
        }
    }
    
    private Enrollment mapResultSetToEnrollment(ResultSet rs) throws SQLException {
        Enrollment enrollment = new Enrollment();
        enrollment.setId(rs.getInt("id"));
        enrollment.setStudentId(rs.getInt("student_id"));
        enrollment.setStudentName(rs.getString("student_name"));
        enrollment.setCourseId(rs.getInt("course_id"));
        enrollment.setCourseName(rs.getString("course_name"));
        enrollment.setCourseCode(rs.getString("course_code"));
        enrollment.setEnrollmentDate(rs.getString("enrollment_date"));
        enrollment.setStatus(rs.getString("status"));
        
        Double grade = (Double) rs.getObject("grade");
        enrollment.setGrade(grade);
        
        return enrollment;
    }
}
