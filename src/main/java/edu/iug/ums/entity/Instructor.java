package edu.iug.ums.entity;

public class Instructor extends Person {
    private static final long serialVersionUID = 1L;
    private int departmentId;

    public Instructor(int id, String name, String password, int departmentId) {
        super(id, name, password);
        this.departmentId = departmentId;
    }

    public int getDepartmentId() { return departmentId; }
    public void setDepartmentId(int departmentId) { this.departmentId = departmentId; }

    @Override
    public String toString() { return super.toString() + " | Department: " + departmentId; }
}
