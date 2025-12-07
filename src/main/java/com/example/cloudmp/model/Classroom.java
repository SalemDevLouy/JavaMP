package com.example.cloudmp.model;

/**
 * Classroom model - قاعة الدرس
 */
public class Classroom {
    private Integer id;
    private String name;
    private String building;
    private Integer capacity;
    private String equipments;
    private String status; // available, occupied, maintenance

    // Default constructor for object creation
    public Classroom() {}

    // Getters and Setters
    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getBuilding() { return building; }
    public void setBuilding(String building) { this.building = building; }

    public Integer getCapacity() { return capacity; }
    public void setCapacity(Integer capacity) { this.capacity = capacity; }

    public String getEquipments() { return equipments; }
    public void setEquipments(String equipments) { this.equipments = equipments; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    @Override
    public String toString() {
        return name + " (" + building + ", Capacity: " + capacity + ")";
    }
}
