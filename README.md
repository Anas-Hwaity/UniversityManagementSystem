# University Management System

Software Engineering (CSCI 2313) :: Islamic University of Gaza  
Anas Al Hwaity :: 120250613 :: 1st semester 2026/2027  
Dr. Abdelkareem Alashqar

A Java-based project for the Running Project requirement in Software Engineering, using OOP, ArrayList, Dashboard dialogs, and binary-file persistence through Serializable.

## Run in NetBeans

1. Extract the ZIP and open the directory containing pom.xml as a Maven project.
2. Use JDK 17 or newer (set the project Java platform if needed).
3. Clean and Build, then Run (F6).
4. The first run creates university-se.bin with fictional demonstration data.
   Changes are saved after each successful administration or registration action.
5. Close or cancel the login dialog to exit. Logout returns to the login dialog.

## Demo login

Role | ID | Password
---|---|---
Administrator | 1 | admin123
Student | 1001, 1002, 1003 | student123
Lecturer | 2001, 2002 | lecturer123

Select the role, enter ID and password in the dialog screen.

## Scope

- Student: view their own courses and register for another course.
- Lecturer: view their assigned courses and the students enrolled in those courses.
- Administrator: view, add, edit and delete students, lecturers, departments and courses, view, add and remove registrations. Linked records must be unlinked first.
- Login / logout; persistent data: basic validation.

## Classes

- Boundary package: Main.
- Control package: UniversityManagement and DataFile.
- Entity package: Person (abstract), Student, Instructor, Administrator, Department, Course and Registration.

UniversityManagement stores five ArrayLists and contains the business operations.
Main handles the simple dialogs. DataFile uses ObjectOutputStream and ObjectInputStream.
