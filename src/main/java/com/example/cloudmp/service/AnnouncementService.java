package com.example.cloudmp.service;

import com.example.cloudmp.model.Announcement;
import com.example.cloudmp.model.User;
import com.example.cloudmp.repository.AnnouncementRepository;
import com.example.cloudmp.service.PermissionService.UnauthorizedException;

import java.util.List;

/**
 * AnnouncementService - Business logic for announcement management with authorization
 */
public class AnnouncementService {
    private final AnnouncementRepository repository;
    
    public AnnouncementService() {
        this.repository = new AnnouncementRepository();
    }
    
    /**
     * Get all announcements (everyone can view)
     */
    public List<Announcement> getAllAnnouncements(User currentUser) throws UnauthorizedException {
        PermissionService.requirePermission(
            PermissionService.canViewAnnouncements(currentUser),
            "view announcements"
        );
        return repository.getAllAnnouncements();
    }
    
    /**
     * Get announcements for specific audience
     * Filters based on user's role
     */
    public List<Announcement> getMyAnnouncements(User currentUser) throws UnauthorizedException {
        PermissionService.requirePermission(
            PermissionService.canViewAnnouncements(currentUser),
            "view announcements"
        );
        
        String audience = null;
        if (PermissionService.isStudent(currentUser)) {
            audience = "students";
        } else if (PermissionService.isTeacher(currentUser)) {
            audience = "teachers";
        } else if (PermissionService.isWorker(currentUser)) {
            audience = "workers";
        }
        
        if (audience != null) {
            return repository.getAnnouncementsByAudience(audience);
        }
        
        return repository.getAllAnnouncements();
    }
    
    /**
     * Create announcement (Admin/Manager/Teacher)
     */
    public boolean createAnnouncement(User currentUser, Announcement announcement) throws UnauthorizedException {
        PermissionService.requirePermission(
            PermissionService.canCreateAnnouncements(currentUser),
            "create announcements"
        );
        
        // Validate
        if (announcement.getTitle() == null || announcement.getTitle().trim().isEmpty()) {
            throw new IllegalArgumentException("Announcement title is required");
        }
        if (announcement.getContent() == null || announcement.getContent().trim().isEmpty()) {
            throw new IllegalArgumentException("Announcement content is required");
        }
        if (announcement.getTargetAudience() == null || announcement.getTargetAudience().trim().isEmpty()) {
            announcement.setTargetAudience("all");
        }
        
        // Validate audience
        if (!announcement.getTargetAudience().matches("all|students|teachers|workers")) {
            throw new IllegalArgumentException("Invalid audience. Must be: all, students, teachers, or workers");
        }
        
        // Set author
        announcement.setAuthorId(currentUser.getId());
        
        return repository.createAnnouncement(announcement);
    }
    
    /**
     * Delete announcement
     * Only Admin or the author can delete
     */
    public boolean deleteAnnouncement(User currentUser, int announcementId, int authorId) throws UnauthorizedException {
        PermissionService.requirePermission(
            PermissionService.canDeleteAnnouncement(currentUser, authorId),
            "delete this announcement"
        );
        return repository.deleteAnnouncement(announcementId);
    }
}
