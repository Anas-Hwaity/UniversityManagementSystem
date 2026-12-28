package edu.iug.ums.entity;

import java.io.Serializable;

public class Registration implements Serializable {
    private static final long serialVersionUID = 1L;
    private final int studentId;
    private final int courseId;

    public Registration(int studentId, int courseId) {
        this.studentId = studentId;
        this.courseId = courseId;
    }

    public int getStudentId() { return studentId; }
    public int getCourseId() { return courseId; }
}
