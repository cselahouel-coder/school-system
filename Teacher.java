package com.school.model;

import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;

public class Teacher extends Person {
    private final StringProperty department;
    private final StringProperty subjectTaught;
    private final StringProperty hireDate;

    public Teacher(String id, String firstName, String lastName, String email, String phone,
                   String department, String subjectTaught, String hireDate) {
        super(id, firstName, lastName, email, phone);
        this.department = new SimpleStringProperty(this, "department", department);
        this.subjectTaught = new SimpleStringProperty(this, "subjectTaught", subjectTaught);
        this.hireDate = new SimpleStringProperty(this, "hireDate", hireDate);
    }

    public final String getDepartment() {
        return department.get();
    }

    public final void setDepartment(String value) {
        department.set(value);
    }

    public final StringProperty departmentProperty() {
        return department;
    }

    public final String getSubjectTaught() {
        return subjectTaught.get();
    }

    public final void setSubjectTaught(String value) {
        subjectTaught.set(value);
    }

    public final StringProperty subjectTaughtProperty() {
        return subjectTaught;
    }

    public final String getHireDate() {
        return hireDate.get();
    }

    public final void setHireDate(String value) {
        hireDate.set(value);
    }

    public final StringProperty hireDateProperty() {
        return hireDate;
    }

    @Override
    public String getRole() {
        return "Teacher";
    }
}
