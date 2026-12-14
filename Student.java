package com.school.model;

import javafx.beans.property.DoubleProperty;
import javafx.beans.property.SimpleDoubleProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;
import javafx.collections.ObservableList;

public class Student extends Person {
    private final StringProperty major;
    private final StringProperty academicYear;
    private final DoubleProperty gpa;

    public Student(String id, String firstName, String lastName, String email, String phone,
                   String major, String academicYear) {
        super(id, firstName, lastName, email, phone);
        this.major = new SimpleStringProperty(this, "major", major);
        this.academicYear = new SimpleStringProperty(this, "academicYear", academicYear);
        this.gpa = new SimpleDoubleProperty(this, "gpa", 0.0);
    }

    public final String getMajor() {
        return major.get();
    }

    public final void setMajor(String value) {
        major.set(value);
    }

    public final StringProperty majorProperty() {
        return major;
    }

    public final String getAcademicYear() {
        return academicYear.get();
    }

    public final void setAcademicYear(String value) {
        academicYear.set(value);
    }

    public final StringProperty academicYearProperty() {
        return academicYear;
    }

    public final double getGpa() {
        return gpa.get();
    }

    public final void setGpa(double value) {
        gpa.set(value);
    }

    public final DoubleProperty gpaProperty() {
        return gpa;
    }

    public void recalculateGpa(ObservableList<GradeRecord> grades) {
        double sum = 0.0;
        int count = 0;
        for (GradeRecord grade : grades) {
            if (grade.getStudentId().equals(getId())) {
                sum += grade.getFinalGrade();
                count++;
            }
        }
        setGpa(count == 0 ? 0.0 : Math.round((sum / count) / 20.0 * 4.0 * 100.0) / 100.0);
    }

    @Override
    public String getRole() {
        return "Student";
    }
}
