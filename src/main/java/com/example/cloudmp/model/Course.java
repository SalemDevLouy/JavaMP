package com.example.cloudmp.model;

/**
 * Course model - المادة الدراسية
 */
public class Course {
    private Integer id;
    private String name;
    private String code;
    private Integer departmentId;
    private Integer teacherId;
    private String teacherName;
    private Integer credits;
    private Integer maxStudents;
    private Integer currentStudents;
    private String description;

    public Course() {}

    public Course(Integer id, String name, String code, Integer departmentId, 
                  Integer teacherId, Integer credits, Integer maxStudents, String description) {
        this.id = id;
        this.name = name;
        this.code = code;
        this.departmentId = departmentId;
        this.teacherId = teacherId;
        this.credits = credits;
        this.maxStudents = maxStudents;
        this.description = description;
    }

    // Getters and Setters
    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }

    public Integer getDepartmentId() { return departmentId; }
    public void setDepartmentId(Integer departmentId) { this.departmentId = departmentId; }

    public Integer getTeacherId() { return teacherId; }
    public void setTeacherId(Integer teacherId) { this.teacherId = teacherId; }

    public String getTeacherName() { return teacherName; }
    public void setTeacherName(String teacherName) { this.teacherName = teacherName; }

    public Integer getCredits() { return credits; }
    public void setCredits(Integer credits) { this.credits = credits; }

    public Integer getMaxStudents() { return maxStudents; }
    public void setMaxStudents(Integer maxStudents) { this.maxStudents = maxStudents; }

    public Integer getCurrentStudents() { return currentStudents; }
    public void setCurrentStudents(Integer currentStudents) { this.currentStudents = currentStudents; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    @Override
    public String toString() {
        return code + " - " + name + " (" + credits + " credits)";
    }
}
