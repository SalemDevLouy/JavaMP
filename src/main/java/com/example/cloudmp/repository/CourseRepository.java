package com.example.cloudmp.repository;

import com.example.cloudmp.repo.DBConnection;
import com.example.cloudmp.model.Course;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Repository for Course database operations
 */
public class CourseRepository {
    
    public List<Course> getAllCourses() {
        List<Course> courses = new ArrayList<>();
        String sql = "SELECT c.*, u.nom AS teacher_name " +
                    "FROM courses c " +
                    "LEFT JOIN users u ON c.teacher_id = u.id " +
                    "ORDER BY c.code";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            
            while (rs.next()) {
                courses.add(mapResultSetToCourse(rs));
            }
        } catch (SQLException e) {
            System.err.println("Error getting courses: " + e.getMessage());
        }
        
        return courses;
    }
    
    public List<Course> getCoursesByDepartment(int departmentId) {
        List<Course> courses = new ArrayList<>();
        String sql = "SELECT c.*, u.nom AS teacher_name " +
                    "FROM courses c " +
                    "LEFT JOIN users u ON c.teacher_id = u.id " +
                    "WHERE c.department_id = ? " +
                    "ORDER BY c.code";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, departmentId);
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                courses.add(mapResultSetToCourse(rs));
            }
        } catch (SQLException e) {
            System.err.println("Error getting courses by department: " + e.getMessage());
        }
        
        return courses;
    }
    
    public List<Course> getCoursesByTeacher(int teacherId) {
        List<Course> courses = new ArrayList<>();
        String sql = "SELECT c.*, u.nom AS teacher_name " +
                    "FROM courses c " +
                    "LEFT JOIN users u ON c.teacher_id = u.id " +
                    "WHERE c.teacher_id = ? " +
                    "ORDER BY c.code";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, teacherId);
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                courses.add(mapResultSetToCourse(rs));
            }
        } catch (SQLException e) {
            System.err.println("Error getting courses by teacher: " + e.getMessage());
        }
        
        return courses;
    }
    
    public Course getCourseById(int id) {
        String sql = "SELECT c.*, u.nom AS teacher_name " +
                    "FROM courses c " +
                    "LEFT JOIN users u ON c.teacher_id = u.id " +
                    "WHERE c.id = ?";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, id);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                return mapResultSetToCourse(rs);
            }
        } catch (SQLException e) {
            System.err.println("Error getting course: " + e.getMessage());
        }
        
        return null;
    }
    
    public boolean createCourse(Course course) {
        String sql = "INSERT INTO courses (name, code, department_id, teacher_id, credits, max_students, description) " +
                    "VALUES (?, ?, ?, ?, ?, ?, ?)";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, course.getName());
            stmt.setString(2, course.getCode());
            stmt.setInt(3, course.getDepartmentId());
            if (course.getTeacherId() != null) {
                stmt.setInt(4, course.getTeacherId());
            } else {
                stmt.setNull(4, Types.INTEGER);
            }
            stmt.setInt(5, course.getCredits());
            stmt.setInt(6, course.getMaxStudents());
            stmt.setString(7, course.getDescription());
            
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error creating course: " + e.getMessage());
            return false;
        }
    }
    
    public boolean updateCourse(Course course) {
        String sql = "UPDATE courses SET name = ?, code = ?, department_id = ?, teacher_id = ?, " +
                    "credits = ?, max_students = ?, description = ? WHERE id = ?";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, course.getName());
            stmt.setString(2, course.getCode());
            stmt.setInt(3, course.getDepartmentId());
            if (course.getTeacherId() != null) {
                stmt.setInt(4, course.getTeacherId());
            } else {
                stmt.setNull(4, Types.INTEGER);
            }
            stmt.setInt(5, course.getCredits());
            stmt.setInt(6, course.getMaxStudents());
            stmt.setString(7, course.getDescription());
            stmt.setInt(8, course.getId());
            
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error updating course: " + e.getMessage());
            return false;
        }
    }
    
    public boolean deleteCourse(int id) {
        String sql = "DELETE FROM courses WHERE id = ?";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, id);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error deleting course: " + e.getMessage());
            return false;
        }
    }
    
    private Course mapResultSetToCourse(ResultSet rs) throws SQLException {
        Course course = new Course();
        course.setId(rs.getInt("id"));
        course.setName(rs.getString("name"));
        course.setCode(rs.getString("code"));
        course.setDepartmentId(rs.getInt("department_id"));
        course.setTeacherId((Integer) rs.getObject("teacher_id"));
        course.setTeacherName(rs.getString("teacher_name"));
        course.setCredits(rs.getInt("credits"));
        course.setMaxStudents(rs.getInt("max_students"));
        course.setCurrentStudents(rs.getInt("current_students"));
        course.setDescription(rs.getString("description"));
        return course;
    }
}
