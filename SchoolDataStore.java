package com.school.service;

import com.school.model.GradeRecord;
import com.school.model.Student;
import com.school.model.Teacher;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

public class SchoolDataStore {
    private static final SchoolDataStore INSTANCE = new SchoolDataStore();

    public static SchoolDataStore getInstance() {
        return INSTANCE;
    }

    private final ObservableList<Student> students = FXCollections.observableArrayList();
    private final ObservableList<Teacher> teachers = FXCollections.observableArrayList();
    private final ObservableList<GradeRecord> grades = FXCollections.observableArrayList();

    private SchoolDataStore() {
        preload();
    }

    /* ---------- Students ---------- */

    public ObservableList<Student> getStudents() {
        return students;
    }

    public void addStudent(Student student) {
        if (students.stream().anyMatch(s -> s.getId().equalsIgnoreCase(student.getId()))) {
            throw new IllegalArgumentException("A student with ID " + student.getId() + " already exists.");
        }
        students.add(student);
    }

    public void updateStudent(Student student) {
        for (int i = 0; i < students.size(); i++) {
            if (students.get(i).getId().equalsIgnoreCase(student.getId())) {
                students.set(i, student);
                return;
            }
        }
        throw new IllegalArgumentException("Student with ID " + student.getId() + " not found.");
    }

    public void deleteStudent(String id) {
        students.removeIf(s -> s.getId().equalsIgnoreCase(id));
    }

    public Student findStudent(String id) {
        return students.stream().filter(s -> s.getId().equalsIgnoreCase(id)).findFirst().orElse(null);
    }

    public ObservableList<Student> searchStudents(String query) {
        if (query == null || query.isBlank()) {
            return students;
        }
        String q = query.toLowerCase();
        return FXCollections.observableArrayList(
                students.stream()
                        .filter(s -> s.getId().toLowerCase().contains(q)
                                || s.getFirstName().toLowerCase().contains(q)
                                || s.getLastName().toLowerCase().contains(q)
                                || s.getEmail().toLowerCase().contains(q)
                                || s.getMajor().toLowerCase().contains(q))
                        .toList()
        );
    }

    /* ---------- Teachers ---------- */

    public ObservableList<Teacher> getTeachers() {
        return teachers;
    }

    public void addTeacher(Teacher teacher) {
        if (teachers.stream().anyMatch(t -> t.getId().equalsIgnoreCase(teacher.getId()))) {
            throw new IllegalArgumentException("A teacher with ID " + teacher.getId() + " already exists.");
        }
        teachers.add(teacher);
    }

    public void updateTeacher(Teacher teacher) {
        for (int i = 0; i < teachers.size(); i++) {
            if (teachers.get(i).getId().equalsIgnoreCase(teacher.getId())) {
                teachers.set(i, teacher);
                return;
            }
        }
        throw new IllegalArgumentException("Teacher with ID " + teacher.getId() + " not found.");
    }

    public void deleteTeacher(String id) {
        teachers.removeIf(t -> t.getId().equalsIgnoreCase(id));
    }

    public Teacher findTeacher(String id) {
        return teachers.stream().filter(t -> t.getId().equalsIgnoreCase(id)).findFirst().orElse(null);
    }

    public ObservableList<Teacher> searchTeachers(String query) {
        if (query == null || query.isBlank()) {
            return teachers;
        }
        String q = query.toLowerCase();
        return FXCollections.observableArrayList(
                teachers.stream()
                        .filter(t -> t.getId().toLowerCase().contains(q)
                                || t.getFirstName().toLowerCase().contains(q)
                                || t.getLastName().toLowerCase().contains(q)
                                || t.getEmail().toLowerCase().contains(q)
                                || t.getDepartment().toLowerCase().contains(q))
                        .toList()
        );
    }

    /* ---------- Grades ---------- */

    public ObservableList<GradeRecord> getGrades() {
        return grades;
    }

    public void addGrade(GradeRecord grade) {
        grades.add(grade);
        recalcAllGpas();
    }

    public void updateGrade(GradeRecord grade) {
        for (int i = 0; i < grades.size(); i++) {
            if (grades.get(i).getStudentId().equals(grade.getStudentId())
                    && grades.get(i).getSubject().equals(grade.getSubject())) {
                grades.set(i, grade);
                recalcAllGpas();
                return;
            }
        }
        throw new IllegalArgumentException("Grade record not found.");
    }

    public void deleteGrade(String studentId, String subject) {
        grades.removeIf(g -> g.getStudentId().equals(studentId) && g.getSubject().equals(subject));
        recalcAllGpas();
    }

    public ObservableList<GradeRecord> searchGrades(String query) {
        if (query == null || query.isBlank()) {
            return grades;
        }
        String q = query.toLowerCase();
        return FXCollections.observableArrayList(
                grades.stream()
                        .filter(g -> g.getStudentId().toLowerCase().contains(q)
                                || g.getStudentName().toLowerCase().contains(q)
                                || g.getSubject().toLowerCase().contains(q))
                        .toList()
        );
    }

    public void recalcAllGpas() {
        for (Student s : students) {
            s.recalculateGpa(grades);
        }
    }

    private void preload() {
        addStudent(new Student("S001", "Alice", "Martin", "alice.martin@school.edu", "0601020304",
                "Computer Science", "2"));
        addStudent(new Student("S002", "Bob", "Durand", "bob.durand@school.edu", "0601020305",
                "Mathematics", "3"));
        addStudent(new Student("S003", "Clara", "Moreau", "clara.moreau@school.edu", "0601020306",
                "Physics", "1"));

        addTeacher(new Teacher("T001", "David", "Bernard", "david.bernard@school.edu", "0601020307",
                "Computer Science", "Programming", "2018-09-01"));
        addTeacher(new Teacher("T002", "Eva", "Petit", "eva.petit@school.edu", "0601020308",
                "Mathematics", "Algebra", "2019-09-01"));

        addGrade(new GradeRecord("S001", "Alice Martin", "Programming", 16.0, 14.0));
        addGrade(new GradeRecord("S001", "Alice Martin", "Algebra", 12.0, 10.0));
        addGrade(new GradeRecord("S002", "Bob Durand", "Algebra", 8.0, 6.0));
        addGrade(new GradeRecord("S003", "Clara Moreau", "Programming", 14.0, 15.0));
    }
}
