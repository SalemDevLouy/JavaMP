package com.example.cloudmp.model;

/**
 * Announcement model - إعلان
 */
public class Announcement {
    private Integer id;
    private String title;
    private String content;
    private Integer authorId;
    private String authorName;
    private String authorRole;
    private String targetAudience; // all, students, teachers, workers
    private String createdAt;

    // Default constructor for object creation
    public Announcement() {}

    // Getters and Setters
    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }

    public Integer getAuthorId() { return authorId; }
    public void setAuthorId(Integer authorId) { this.authorId = authorId; }

    public String getAuthorName() { return authorName; }
    public void setAuthorName(String authorName) { this.authorName = authorName; }

    public String getAuthorRole() { return authorRole; }
    public void setAuthorRole(String authorRole) { this.authorRole = authorRole; }

    public String getTargetAudience() { return targetAudience; }
    public void setTargetAudience(String targetAudience) { this.targetAudience = targetAudience; }

    public String getCreatedAt() { return createdAt; }
    public void setCreatedAt(String createdAt) { this.createdAt = createdAt; }

    @Override
    public String toString() {
        return "[" + targetAudience.toUpperCase() + "] " + title + " by " + authorName;
    }
}
