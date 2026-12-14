package com.school.model;

import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;

public abstract class Person {
    private final StringProperty id;
    private final StringProperty firstName;
    private final StringProperty lastName;
    private final StringProperty email;
    private final StringProperty phone;

    public Person(String id, String firstName, String lastName, String email, String phone) {
        this.id = new SimpleStringProperty(this, "id", id);
        this.firstName = new SimpleStringProperty(this, "firstName", firstName);
        this.lastName = new SimpleStringProperty(this, "lastName", lastName);
        this.email = new SimpleStringProperty(this, "email", email);
        this.phone = new SimpleStringProperty(this, "phone", phone);
    }

    public final String getId() {
        return id.get();
    }

    public final void setId(String value) {
        id.set(value);
    }

    public final StringProperty idProperty() {
        return id;
    }

    public final String getFirstName() {
        return firstName.get();
    }

    public final void setFirstName(String value) {
        firstName.set(value);
    }

    public final StringProperty firstNameProperty() {
        return firstName;
    }

    public final String getLastName() {
        return lastName.get();
    }

    public final void setLastName(String value) {
        lastName.set(value);
    }

    public final StringProperty lastNameProperty() {
        return lastName;
    }

    public final String getEmail() {
        return email.get();
    }

    public final void setEmail(String value) {
        email.set(value);
    }

    public final StringProperty emailProperty() {
        return email;
    }

    public final String getPhone() {
        return phone.get();
    }

    public final void setPhone(String value) {
        phone.set(value);
    }

    public final StringProperty phoneProperty() {
        return phone;
    }

    public abstract String getRole();

    @Override
    public String toString() {
        return getClass().getSimpleName() + "[id=" + getId() + ", name=" + getFirstName() + " " + getLastName() + "]";
    }
}
