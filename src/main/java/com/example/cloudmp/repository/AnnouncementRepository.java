package com.example.cloudmp.repository;

import com.example.cloudmp.repo.DBConnection;
import com.example.cloudmp.model.Announcement;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Repository for Announcement database operations
 */
public class AnnouncementRepository {
    
    public List<Announcement> getAllAnnouncements() {
        return getAnnouncements(null);
    }
    
    public List<Announcement> getAnnouncementsByAudience(String audience) {
        return getAnnouncements(audience);
    }
    
    private List<Announcement> getAnnouncements(String audience) {
        List<Announcement> announcements = new ArrayList<>();
        String sql = "SELECT a.*, u.nom AS author_name, u.role AS author_role " +
                    "FROM announcements a " +
                    "JOIN users u ON a.author_id = u.id ";
        
        if (audience != null) {
            sql += "WHERE a.target_audience = ? OR a.target_audience = 'all' ";
        }
        
        sql += "ORDER BY a.created_at DESC";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            if (audience != null) {
                stmt.setString(1, audience);
            }
            
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                Announcement announcement = new Announcement();
                announcement.setId(rs.getInt("id"));
                announcement.setTitle(rs.getString("title"));
                announcement.setContent(rs.getString("content"));
                announcement.setAuthorId(rs.getInt("author_id"));
                announcement.setAuthorName(rs.getString("author_name"));
                announcement.setAuthorRole(rs.getString("author_role"));
                announcement.setTargetAudience(rs.getString("target_audience"));
                announcement.setCreatedAt(rs.getString("created_at"));
                announcements.add(announcement);
            }
        } catch (SQLException e) {
            System.err.println("Error getting announcements: " + e.getMessage());
        }
        
        return announcements;
    }
    
    public boolean createAnnouncement(Announcement announcement) {
        String sql = "INSERT INTO announcements (title, content, author_id, target_audience, created_at) " +
                    "VALUES (?, ?, ?, ?, CURRENT_TIMESTAMP)";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, announcement.getTitle());
            stmt.setString(2, announcement.getContent());
            stmt.setInt(3, announcement.getAuthorId());
            stmt.setString(4, announcement.getTargetAudience());
            
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error creating announcement: " + e.getMessage());
            return false;
        }
    }
    
    public boolean deleteAnnouncement(int id) {
        String sql = "DELETE FROM announcements WHERE id = ?";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, id);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error deleting announcement: " + e.getMessage());
            return false;
        }
    }
}
