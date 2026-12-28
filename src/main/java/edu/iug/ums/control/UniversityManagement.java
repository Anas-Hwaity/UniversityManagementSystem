package edu.iug.ums.control;
import edu.iug.ums.entity.Administrator;
import edu.iug.ums.entity.Course;
import edu.iug.ums.entity.Department;
import edu.iug.ums.entity.Instructor;
import edu.iug.ums.entity.Person;
import edu.iug.ums.entity.Registration;
import edu.iug.ums.entity.Student;


import java.io.Serializable;
import java.util.ArrayList;

public class UniversityManagement implements Serializable {
    private static final long serialVersionUID = 1L;
    private final ArrayList<Student> students = new ArrayList<>();
    private final ArrayList<Instructor> instructors = new ArrayList<>();
    private final ArrayList<Department> departments = new ArrayList<>();
    private final ArrayList<Course> courses = new ArrayList<>();
    private final ArrayList<Registration> registrations = new ArrayList<>();
    private final Administrator admin = new Administrator(1, "Administrator", "admin123");

    public static UniversityManagement sampleData() {
        UniversityManagement system = new UniversityManagement();
        system.addDepartment(1, "Computer Science");
        system.addDepartment(2, "Information Technology");
        system.addStudent(1001, "Student A", "student123", 1);
        system.addStudent(1002, "Student B", "student123", 2);
        system.addStudent(1003, "Student C", "student123", 1);
        system.addInstructor(2001, "Lecturer A", "lecturer123", 1);
        system.addInstructor(2002, "Lecturer B", "lecturer123", 2);
        system.addCourse(1, "CSCI2313", "Software Engineering", 1, 2001);
        system.addCourse(2, "CSCI2302", "Data Structures", 1, 2001);
        system.addCourse(3, "IT1001", "Introduction to IT", 2, 2002);
        system.registerStudent(1001, 1);
        system.registerStudent(1002, 3);
        return system;
    }

    public Person login(String role, int id, String password) {
        Person person = null;
        if (role.equals("Administrator") && admin.getId() == id) person = admin;
        else if (role.equals("Student")) person = findStudent(id);
        else if (role.equals("Lecturer")) person = findInstructor(id);
        if (person != null && person.matchesPassword(password)) return person;
        return null;
    }

    public ArrayList<Student> getStudents() { return new ArrayList<>(students); }
    public ArrayList<Instructor> getInstructors() { return new ArrayList<>(instructors); }
    public ArrayList<Department> getDepartments() { return new ArrayList<>(departments); }
    public ArrayList<Course> getCourses() { return new ArrayList<>(courses); }
    public ArrayList<Registration> getRegistrations() { return new ArrayList<>(registrations); }

    public Student findStudent(int id) {
        for (Student s : students) if (s.getId() == id) return s;
        return null;
    }

    public Instructor findInstructor(int id) {
        for (Instructor i : instructors) if (i.getId() == id) return i;
        return null;
    }

    public Department findDepartment(int id) {
        for (Department d : departments) if (d.getId() == id) return d;
        return null;
    }

    public Course findCourse(int id) {
        for (Course c : courses) if (c.getId() == id) return c;
        return null;
    }

    private Registration findRegistration(int studentId, int courseId) {
        for (Registration r : registrations)
            if (r.getStudentId() == studentId && r.getCourseId() == courseId) return r;
        return null;
    }

    private void checkId(int id) {
        if (id <= 0) throw new IllegalArgumentException("ID must be positive.");
    }

    private void checkText(String text, String label) {
        if (text == null || text.trim().isEmpty())
            throw new IllegalArgumentException(label + " cannot be empty.");
    }

    private void checkDepartment(int id) {
        if (findDepartment(id) == null) throw new IllegalArgumentException("Department not found.");
    }

    private void checkInstructor(int id) {
        if (findInstructor(id) == null) throw new IllegalArgumentException("Lecturer not found.");
    }

    public void addDepartment(int id, String name) {
        checkId(id);
        checkText(name, "Name");
        if (findDepartment(id) != null) throw new IllegalArgumentException("Department ID already exists.");
        departments.add(new Department(id, name));
    }

    public void editDepartment(int id, String name) {
        Department d = findDepartment(id);
        if (d == null) throw new IllegalArgumentException("Department not found.");
        checkText(name, "Name");
        d.setName(name);
    }

    public void deleteDepartment(int id) {
        Department d = findDepartment(id);
        if (d == null) throw new IllegalArgumentException("Department not found.");
        for (Student s : students) if (s.getDepartmentId() == id)
            throw new IllegalArgumentException("Department has students.");
        for (Instructor i : instructors) if (i.getDepartmentId() == id)
            throw new IllegalArgumentException("Department has lecturers.");
        for (Course c : courses) if (c.getDepartmentId() == id)
            throw new IllegalArgumentException("Department has courses.");
        departments.remove(d);
    }

    public void addStudent(int id, String name, String password, int departmentId) {
        checkId(id); checkText(name, "Name"); checkText(password, "Password");
        checkDepartment(departmentId);
        if (findStudent(id) != null) throw new IllegalArgumentException("Student ID already exists.");
        students.add(new Student(id, name, password, departmentId));
    }

    public void editStudent(int id, String name, String password, int departmentId) {
        Student s = findStudent(id);
        if (s == null) throw new IllegalArgumentException("Student not found.");
        checkText(name, "Name"); checkDepartment(departmentId);
        s.setName(name); s.setDepartmentId(departmentId);
        if (!password.isBlank()) s.setPassword(password);
    }

    public void deleteStudent(int id) {
        Student s = findStudent(id);
        if (s == null) throw new IllegalArgumentException("Student not found.");
        for (Registration r : registrations) if (r.getStudentId() == id)
            throw new IllegalArgumentException("Remove the student's registrations first.");
        students.remove(s);
    }

    public void addInstructor(int id, String name, String password, int departmentId) {
        checkId(id); checkText(name, "Name"); checkText(password, "Password");
        checkDepartment(departmentId);
        if (findInstructor(id) != null) throw new IllegalArgumentException("Lecturer ID already exists.");
        instructors.add(new Instructor(id, name, password, departmentId));
    }

    public void editInstructor(int id, String name, String password, int departmentId) {
        Instructor i = findInstructor(id);
        if (i == null) throw new IllegalArgumentException("Lecturer not found.");
        checkText(name, "Name"); checkDepartment(departmentId);
        i.setName(name); i.setDepartmentId(departmentId);
        if (!password.isBlank()) i.setPassword(password);
    }

    public void deleteInstructor(int id) {
        Instructor i = findInstructor(id);
        if (i == null) throw new IllegalArgumentException("Lecturer not found.");
        for (Course c : courses) if (c.getInstructorId() == id)
            throw new IllegalArgumentException("Reassign or remove the lecturer's courses first.");
        instructors.remove(i);
    }

    private void checkCode(String code, int id) {
        checkText(code, "Course code");
        for (Course c : courses)
            if (c.getId() != id && c.getCode().equalsIgnoreCase(code))
                throw new IllegalArgumentException("Course code already exists.");
    }

    public void addCourse(int id, String code, String name, int departmentId, int instructorId) {
        checkId(id); checkText(name, "Name"); checkCode(code, id);
        checkDepartment(departmentId); checkInstructor(instructorId);
        if (findCourse(id) != null) throw new IllegalArgumentException("Course ID already exists.");
        courses.add(new Course(id, code, name, departmentId, instructorId));
    }

    public void editCourse(int id, String code, String name, int departmentId, int instructorId) {
        Course c = findCourse(id);
        if (c == null) throw new IllegalArgumentException("Course not found.");
        checkText(name, "Name"); checkCode(code, id);
        checkDepartment(departmentId); checkInstructor(instructorId);
        c.setCode(code); c.setName(name); c.setDepartmentId(departmentId); c.setInstructorId(instructorId);
    }

    public void deleteCourse(int id) {
        Course c = findCourse(id);
        if (c == null) throw new IllegalArgumentException("Course not found.");
        for (Registration r : registrations) if (r.getCourseId() == id)
            throw new IllegalArgumentException("Remove course registrations first.");
        courses.remove(c);
    }

    public void registerStudent(int studentId, int courseId) {
        if (findStudent(studentId) == null) throw new IllegalArgumentException("Student not found.");
        if (findCourse(courseId) == null) throw new IllegalArgumentException("Course not found.");
        if (findRegistration(studentId, courseId) != null)
            throw new IllegalArgumentException("Student is already registered for this course.");
        registrations.add(new Registration(studentId, courseId));
    }

    public void removeRegistration(int studentId, int courseId) {
        Registration r = findRegistration(studentId, courseId);
        if (r == null) throw new IllegalArgumentException("Registration not found.");
        registrations.remove(r);
    }

    public ArrayList<Course> studentCourses(int studentId) {
        ArrayList<Course> result = new ArrayList<>();
        for (Registration r : registrations)
            if (r.getStudentId() == studentId) result.add(findCourse(r.getCourseId()));
        return result;
    }

    public ArrayList<Course> lecturerCourses(int instructorId) {
        ArrayList<Course> result = new ArrayList<>();
        for (Course c : courses) if (c.getInstructorId() == instructorId) result.add(c);
        return result;
    }

    public ArrayList<Student> courseStudents(int instructorId, int courseId) {
        Course c = findCourse(courseId);
        if (c == null || c.getInstructorId() != instructorId)
            throw new IllegalArgumentException("This course is not assigned to you.");
        ArrayList<Student> result = new ArrayList<>();
        for (Registration r : registrations)
            if (r.getCourseId() == courseId) result.add(findStudent(r.getStudentId()));
        return result;
    }
}
