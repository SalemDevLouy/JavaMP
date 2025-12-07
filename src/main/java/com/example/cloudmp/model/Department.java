package com.example.cloudmp.model;

/**
 * Department model - القسم الأكاديمي
 */
public class Department {
    private Integer id;
    private String name;
    private String code;
    private Integer managerId;
    private String managerName;
    private String description;

    // Default constructor for object creation
    public Department() {}

    // Getters and Setters
    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }

    public Integer getManagerId() { return managerId; }
    public void setManagerId(Integer managerId) { this.managerId = managerId; }

    public String getManagerName() { return managerName; }
    public void setManagerName(String managerName) { this.managerName = managerName; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    @Override
    public String toString() {
        return code + " - " + name;
    }
}
