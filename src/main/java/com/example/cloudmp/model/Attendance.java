package com.example.cloudmp.model;

/**
 * Attendance model - الحضور
 */
public class Attendance {
    private Integer id;
    private Integer scheduleId;
    private Integer studentId;
    private String studentName;
    private String courseName;
    private String sessionDate;
    private String status; // present, absent, late, excused

    // Default constructor for object creation
    public Attendance() {}

    // Getters and Setters
    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public Integer getScheduleId() { return scheduleId; }
    public void setScheduleId(Integer scheduleId) { this.scheduleId = scheduleId; }

    public Integer getStudentId() { return studentId; }
    public void setStudentId(Integer studentId) { this.studentId = studentId; }

    public String getStudentName() { return studentName; }
    public void setStudentName(String studentName) { this.studentName = studentName; }

    public String getCourseName() { return courseName; }
    public void setCourseName(String courseName) { this.courseName = courseName; }

    public String getSessionDate() { return sessionDate; }
    public void setSessionDate(String sessionDate) { this.sessionDate = sessionDate; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    @Override
    public String toString() {
        return studentName + " - " + courseName + " (" + sessionDate + "): " + status;
    }
}
