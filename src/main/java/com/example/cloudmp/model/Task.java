package com.example.cloudmp.model;

/**
 * Task model - مهمة العامل
 */
public class Task {
    private Integer id;
    private Integer workerId;
    private String workerName;
    private String title;
    private String description;
    private String priority; // high, medium, low
    private String status; // pending, in_progress, completed
    private String assignedDate;
    private String completedDate;

    // Default constructor for object creation
    public Task() {}

    // Getters and Setters
    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public Integer getWorkerId() { return workerId; }
    public void setWorkerId(Integer workerId) { this.workerId = workerId; }

    public String getWorkerName() { return workerName; }
    public void setWorkerName(String workerName) { this.workerName = workerName; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getPriority() { return priority; }
    public void setPriority(String priority) { this.priority = priority; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getAssignedDate() { return assignedDate; }
    public void setAssignedDate(String assignedDate) { this.assignedDate = assignedDate; }

    public String getCompletedDate() { return completedDate; }
    public void setCompletedDate(String completedDate) { this.completedDate = completedDate; }

    @Override
    public String toString() {
        return "[" + priority.toUpperCase() + "] " + title + " - " + status;
    }
}
