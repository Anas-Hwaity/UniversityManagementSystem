package edu.iug.ums.entity;

import java.io.Serializable;

public class Course implements Serializable {
    private static final long serialVersionUID = 1L;
    private final int id;
    private String code;
    private String name;
    private int departmentId;
    private int instructorId;

    public Course(int id, String code, String name, int departmentId, int instructorId) {
        this.id = id;
        this.code = code;
        this.name = name;
        this.departmentId = departmentId;
        this.instructorId = instructorId;
    }

    public int getId() { return id; }
    public String getCode() { return code; }
    public String getName() { return name; }
    public int getDepartmentId() { return departmentId; }
    public int getInstructorId() { return instructorId; }
    public void setCode(String code) { this.code = code; }
    public void setName(String name) { this.name = name; }
    public void setDepartmentId(int departmentId) { this.departmentId = departmentId; }
    public void setInstructorId(int instructorId) { this.instructorId = instructorId; }

    @Override
    public String toString() { return id + " - " + code + " - " + name; }
}
