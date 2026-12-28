package edu.iug.ums.boundary;
import edu.iug.ums.control.DataFile;
import edu.iug.ums.control.UniversityManagement;
import edu.iug.ums.entity.Administrator;
import edu.iug.ums.entity.Course;
import edu.iug.ums.entity.Department;
import edu.iug.ums.entity.Instructor;
import edu.iug.ums.entity.Person;
import edu.iug.ums.entity.Registration;
import edu.iug.ums.entity.Student;


import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import javax.swing.JOptionPane;
import javax.swing.JComboBox;
import javax.swing.JTextField;
import javax.swing.JPasswordField;

public class Main {
    private static final File FILE = new File("university-se.bin");
    private static UniversityManagement university;

    public static void main(String[] args) {
        try {
            university = DataFile.load(FILE);
        } catch (IOException | ClassNotFoundException e) {
            message("Could not load university data. The existing data file was not reset.\n" + e.getMessage());
            return;
        }
        while (true) {
            Person user = login();
            if (user == null) return;
            if (user instanceof Administrator) adminMenu();
            else if (user instanceof Student) studentMenu((Student) user);
            else if (user instanceof Instructor) lecturerMenu((Instructor) user);
        }
    }

    // One standard JOptionPane dialog for the role, ID and password.
    private static Person login() {
        while (true) {
            String[] roles = {"Student", "Administrator", "Lecturer"};
            JComboBox<String> role = new JComboBox<>(roles);
            JTextField id = new JTextField(12);
            JPasswordField password = new JPasswordField(12);
            Object[] fields = {"Role", role, "ID", id, "Password", password};
            int answer = JOptionPane.showConfirmDialog(null, fields,
                    "University Management System - Login", JOptionPane.OK_CANCEL_OPTION);
            if (answer != JOptionPane.OK_OPTION) return null;
            try {
                Person user = university.login((String) role.getSelectedItem(),
                        Integer.parseInt(id.getText().trim()), new String(password.getPassword()));
                if (user != null) return user;
                message("Incorrect role, ID or password.");
            } catch (NumberFormatException e) {
                message("Enter a numeric ID.");
            }
        }
    }

    private static void studentMenu(Student student) {
        while (true) {
            String choice = menu("Student: " + student.getName(),
                    new String[]{"View enrolled courses", "Register for a course", "Logout"});
            if (choice == null || choice.equals("Logout")) return;
            try {
                if (choice.equals("View enrolled courses")) {
                    message(courseList(university.studentCourses(student.getId())));
                } else {
                    int courseId = askId("Available courses:\n" + courseList(university.getCourses()) + "\nEnter course ID:");
                    if (courseId == -1) continue;
                    university.registerStudent(student.getId(), courseId);
                    save();
                }
            } catch (IllegalArgumentException e) {
                message(e.getMessage());
            }
        }
    }

    private static void lecturerMenu(Instructor instructor) {
        while (true) {
            String choice = menu("Lecturer: " + instructor.getName(),
                    new String[]{"View assigned courses", "View course students", "Logout"});
            if (choice == null || choice.equals("Logout")) return;
            try {
                ArrayList<Course> assigned = university.lecturerCourses(instructor.getId());
                if (choice.equals("View assigned courses")) {
                    message(courseList(assigned));
                } else if (assigned.isEmpty()) {
                    message("No courses are assigned to you.");
                } else {
                    int id = askId("Your courses:\n" + courseList(assigned) + "\nEnter course ID:");
                    if (id == -1) continue;
                    ArrayList<Student> students = university.courseStudents(instructor.getId(), id);
                    message("Students enrolled in " + university.findCourse(id).getCode() + ":\n" + studentList(students));
                }
            } catch (IllegalArgumentException e) {
                message(e.getMessage());
            }
        }
    }

    private static void adminMenu() {
        while (true) {
            String choice = menu("Administrator",
                    new String[]{"Manage students", "Manage lecturers", "Manage courses",
                    "Manage departments", "Manage registrations", "Logout"});
            if (choice == null || choice.equals("Logout")) return;
            if (choice.equals("Manage registrations")) registrationMenu();
            else manageMenu(choice);
        }
    }

    private static void manageMenu(String type) {
        while (true) {
            String action = menu(type, new String[]{"View all", "Add", "Edit", "Delete", "Back"});
            if (action == null || action.equals("Back")) return;
            try {
                if (action.equals("View all")) {
                    message(records(type));
                    continue;
                }
                if (action.equals("Delete")) {
                    int id = askId(records(type) + "\nEnter ID to delete:");
                    if (id == -1 || !confirm("Delete record " + id + "?")) continue;
                    delete(type, id);
                } else if (action.equals("Add")) {
                    if (!add(type)) continue;
                } else {
                    if (!edit(type)) continue;
                }
                save();
            } catch (IllegalArgumentException e) {
                message(e.getMessage());
            }
        }
    }

    private static String records(String type) {
        switch (type) {
            case "Manage students": return studentList(university.getStudents());
            case "Manage lecturers": return instructorList(university.getInstructors());
            case "Manage departments": return departmentList(university.getDepartments());
            case "Manage courses": return courseList(university.getCourses());
            default: throw new IllegalArgumentException("Unknown record type.");
        }
    }

    private static int departmentId(String defaultValue) {
        return askId("Departments:\n" + departmentList(university.getDepartments()) + "\nEnter department ID:", defaultValue);
    }

    private static int instructorId(String defaultValue) {
        return askId("Lecturers:\n" + instructorList(university.getInstructors()) + "\nEnter lecturer ID:", defaultValue);
    }

    private static boolean add(String type) {
        int id = askId("New ID:");
        if (id == -1) return false;
        String name = ask("Name:", "");
        if (name == null) return false;

        if (type.equals("Manage departments")) {
            university.addDepartment(id, name);
            return true;
        }

        if (type.equals("Manage courses")) {
            String code = ask("Course code:", "");
            if (code == null) return false;
            int department = departmentId("");
            if (department == -1) return false;
            int lecturer = instructorId("");
            if (lecturer == -1) return false;
            university.addCourse(id, code, name, department, lecturer);
            return true;
        }

        String password = askPassword("New password:");
        if (password == null) return false;
        int department = departmentId("");
        if (department == -1) return false;

        if (type.equals("Manage students")) university.addStudent(id, name, password, department);
        else university.addInstructor(id, name, password, department);
        return true;
    }

    private static boolean edit(String type) {
        int id = askId(records(type) + "\nEnter ID to edit:");
        if (id == -1) return false;

        if (type.equals("Manage students")) {
            Student s = university.findStudent(id);
            if (s == null) throw new IllegalArgumentException("Student not found.");
            String name = ask("Name:", s.getName());
            if (name == null) return false;
            String password = askPassword("New password (leave empty to keep current):");
            if (password == null) return false;
            int department = departmentId("" + s.getDepartmentId());
            if (department == -1) return false;
            university.editStudent(id, name, password, department);
        } else if (type.equals("Manage lecturers")) {
            Instructor i = university.findInstructor(id);
            if (i == null) throw new IllegalArgumentException("Lecturer not found.");
            String name = ask("Name:", i.getName());
            if (name == null) return false;
            String password = askPassword("New password (leave empty to keep current):");
            if (password == null) return false;
            int department = departmentId("" + i.getDepartmentId());
            if (department == -1) return false;
            university.editInstructor(id, name, password, department);
        } else if (type.equals("Manage departments")) {
            Department d = university.findDepartment(id);
            if (d == null) throw new IllegalArgumentException("Department not found.");
            String name = ask("Name:", d.getName());
            if (name == null) return false;
            university.editDepartment(id, name);
        } else {
            Course c = university.findCourse(id);
            if (c == null) throw new IllegalArgumentException("Course not found.");
            String code = ask("Course code:", c.getCode());
            if (code == null) return false;
            String name = ask("Name:", c.getName());
            if (name == null) return false;
            int department = departmentId("" + c.getDepartmentId());
            if (department == -1) return false;
            int lecturer = instructorId("" + c.getInstructorId());
            if (lecturer == -1) return false;
            university.editCourse(id, code, name, department, lecturer);
        }
        return true;
    }

    private static void delete(String type, int id) {
        switch (type) {
            case "Manage students": university.deleteStudent(id); break;
            case "Manage lecturers": university.deleteInstructor(id); break;
            case "Manage departments": university.deleteDepartment(id); break;
            case "Manage courses": university.deleteCourse(id); break;
        }
    }

    private static void registrationMenu() {
        while (true) {
            String action = menu("Manage registrations", new String[]{"View all", "Add registration", "Remove registration", "Back"});
            if (action == null || action.equals("Back")) return;
            try {
                if (action.equals("View all")) {
                    message(registrationList());
                    continue;
                }
                int studentId = askId("Students:\n" + studentList(university.getStudents()) + "\nEnter student ID:");
                if (studentId == -1) continue;
                int courseId = askId("Courses:\n" + courseList(university.getCourses()) + "\nEnter course ID:");
                if (courseId == -1) continue;
                if (action.equals("Add registration")) university.registerStudent(studentId, courseId);
                else {
                    if (!confirm("Remove this registration?")) continue;
                    university.removeRegistration(studentId, courseId);
                }
                save();
            } catch (IllegalArgumentException e) {
                message(e.getMessage());
            }
        }
    }

    private static String registrationList() {
        String text = "";
        for (Registration r : university.getRegistrations())
            text += university.findStudent(r.getStudentId()) + " | " + university.findCourse(r.getCourseId()) + "\n";
        return text.isEmpty() ? "No registrations." : text;
    }

    private static String courseList(ArrayList<Course> courses) {
        String text = "";
        for (Course c : courses) {
            text += c + "\n  Department: " + university.findDepartment(c.getDepartmentId()).getName()
                    + " | Lecturer: " + university.findInstructor(c.getInstructorId()).getName() + "\n";
        }
        return text.isEmpty() ? "No courses." : text;
    }

    private static String studentList(ArrayList<Student> students) {
        String text = "";
        for (Student student : students) text += student + "\n";
        return text.isEmpty() ? "No records." : text;
    }

    private static String instructorList(ArrayList<Instructor> instructors) {
        String text = "";
        for (Instructor instructor : instructors) text += instructor + "\n";
        return text.isEmpty() ? "No records." : text;
    }

    private static String departmentList(ArrayList<Department> departments) {
        String text = "";
        for (Department department : departments) text += department + "\n";
        return text.isEmpty() ? "No records." : text;
    }

    private static void save() {
        try {
            DataFile.save(FILE, university);
            message("Changes saved successfully.");
        } catch (IOException e) {
            message("Could not save the change. The application will restore the last saved data.\n" + e.getMessage());
            try {
                university = DataFile.load(FILE);
            } catch (IOException | ClassNotFoundException error) {
                message("Could not restore the data. Close and check the file.");
                System.exit(1);
            }
        }
    }

    private static String menu(String title, String[] options) {
        return (String) JOptionPane.showInputDialog(null, "Choose an option:", title,
                JOptionPane.PLAIN_MESSAGE, null, options, options[0]);
    }

    private static String ask(String prompt, String initial) {
        String value = JOptionPane.showInputDialog(null, prompt, initial);
        if (value == null) return null;
        return value.trim();
    }

    private static String askPassword(String prompt) {
        JPasswordField field = new JPasswordField(12);
        int result = JOptionPane.showConfirmDialog(null, new Object[]{prompt, field},
                "Password", JOptionPane.OK_CANCEL_OPTION);
        if (result != JOptionPane.OK_OPTION) return null;
        return new String(field.getPassword());
    }

    private static int askId(String prompt) { return askId(prompt, ""); }

    private static int askId(String prompt, String initial) {
        String value = ask(prompt, initial);
        if (value == null) return -1;
        try {
            int id = Integer.parseInt(value);
            if (id <= 0) throw new IllegalArgumentException("ID must be positive.");
            return id;
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Enter a valid numeric ID.");
        }
    }

    private static boolean confirm(String prompt) {
        return JOptionPane.showConfirmDialog(null, prompt, "Confirm",
                JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION;
    }

    private static void message(String message) {
        JOptionPane.showMessageDialog(null, message);
    }
}
