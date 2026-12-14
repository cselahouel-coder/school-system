package com.school.ui;

import com.school.model.GradeRecord;
import com.school.model.Student;
import com.school.service.SchoolDataStore;
import javafx.collections.FXCollections;
import javafx.collections.transformation.FilteredList;
import javafx.geometry.Insets;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;
import javafx.geometry.Pos;
import javafx.scene.text.Text;

public class StudentView {
    private final SchoolDataStore store = SchoolDataStore.getInstance();
    private final BorderPane root = new BorderPane();
    private final TableView<Student> table = new TableView<>();
    private final FilteredList<Student> filtered = new FilteredList<>(store.getStudents());
    private final TextField idField = new TextField();
    private final TextField firstNameField = new TextField();
    private final TextField lastNameField = new TextField();
    private final TextField emailField = new TextField();
    private final TextField majorField = new TextField();
    private final TextField yearField = new TextField();
    private final TextField searchField = new TextField();
    private Student selected;

    public StudentView() {
        root.setPadding(new Insets(16));
        root.setTop(buildForm());
        root.setCenter(buildTable());
        refreshTable();
        refreshGpa();
    }

    private Parent buildForm() {
        GridPane form = new GridPane();
        form.setHgap(10);
        form.setVgap(8);
        form.setPadding(new Insets(0, 0, 10, 0));

        addRow(form, 0, "ID", idField);
        addRow(form, 1, "First Name", firstNameField);
        addRow(form, 2, "Last Name", lastNameField);
        addRow(form, 3, "Email", emailField);
        addRow(form, 4, "Major", majorField);
        addRow(form, 5, "Year", yearField);

        Button addBtn = button("Add", "btn-primary", e -> addStudent());
        Button updateBtn = button("Update", "btn-primary", e -> updateStudent());
        Button deleteBtn = button("Delete", "btn-danger", e -> deleteStudent());
        Button clearBtn = button("Clear", "btn-outline", e -> clearForm());
        HBox buttons = new HBox(10, addBtn, updateBtn, deleteBtn, clearBtn);

        searchField.setPromptText("Search students...");
        HBox search = new HBox(10, new Label("Search:"), searchField);
        search.setAlignment(Pos.CENTER_LEFT);

        VBox top = new VBox(12, form, buttons, search);
        top.setPadding(new Insets(0, 0, 16, 0));
        return top;
    }

    private void addRow(GridPane form, int row, String label, TextField field) {
        form.add(new Label(label), 0, row);
        form.add(field, 1, row);
        field.setPrefWidth(170);
    }

    private Parent buildTable() {
        TableColumn<Student, String> idCol = new TableColumn<>("ID");
        idCol.setCellValueFactory(new PropertyValueFactory<>("id"));
        TableColumn<Student, String> firstNameCol = new TableColumn<>("First Name");
        firstNameCol.setCellValueFactory(new PropertyValueFactory<>("firstName"));
        TableColumn<Student, String> lastNameCol = new TableColumn<>("Last Name");
        lastNameCol.setCellValueFactory(new PropertyValueFactory<>("lastName"));
        TableColumn<Student, String> emailCol = new TableColumn<>("Email");
        emailCol.setCellValueFactory(new PropertyValueFactory<>("email"));
        TableColumn<Student, String> majorCol = new TableColumn<>("Major");
        majorCol.setCellValueFactory(new PropertyValueFactory<>("major"));
        TableColumn<Student, String> yearCol = new TableColumn<>("Year");
        yearCol.setCellValueFactory(new PropertyValueFactory<>("academicYear"));
        TableColumn<Student, Number> gpaCol = new TableColumn<>("GPA");
        gpaCol.setCellValueFactory(new PropertyValueFactory<>("gpa"));

        table.setItems(filtered);
        table.getColumns().addAll(idCol, firstNameCol, lastNameCol, emailCol, majorCol, yearCol, gpaCol);
        table.setPrefHeight(420);

        table.getSelectionModel().selectedItemProperty().addListener((obs, old, sel) -> {
            selected = sel;
            if (sel != null) {
                populateForm(sel);
            }
        });

        searchField.textProperty().addListener((obs, old, text) -> {
            filtered.setPredicate(s -> {
                if (text == null || text.isBlank()) {
                    return true;
                }
                String q = text.toLowerCase();
                return s.getId().toLowerCase().contains(q)
                        || s.getFirstName().toLowerCase().contains(q)
                        || s.getLastName().toLowerCase().contains(q)
                        || s.getEmail().toLowerCase().contains(q)
                        || s.getMajor().toLowerCase().contains(q);
            });
        });

        return table;
    }

    private void populateForm(Student s) {
        idField.setText(s.getId());
        firstNameField.setText(s.getFirstName());
        lastNameField.setText(s.getLastName());
        emailField.setText(s.getEmail());
        majorField.setText(s.getMajor());
        yearField.setText(s.getAcademicYear());
    }

    private void clearForm() {
        idField.clear();
        firstNameField.clear();
        lastNameField.clear();
        emailField.clear();
        majorField.clear();
        yearField.clear();
        selected = null;
        table.getSelectionModel().clearSelection();
    }

    private void addStudent() {
        if (idField.getText().isBlank() || firstNameField.getText().isBlank() || lastNameField.getText().isBlank()) {
            showAlert("ID, First Name and Last Name are required.");
            return;
        }
        Student s = new Student(idField.getText().trim(), firstNameField.getText().trim(),
                lastNameField.getText().trim(), emailField.getText().trim(), "",
                majorField.getText().trim(), yearField.getText().trim());
        try {
            store.addStudent(s);
            refreshTable();
            refreshGpa();
            clearForm();
        } catch (IllegalArgumentException ex) {
            showAlert(ex.getMessage());
        }
    }

    private void updateStudent() {
        if (selected == null) {
            showAlert("Select a student to update.");
            return;
        }
        selected.setFirstName(firstNameField.getText().trim());
        selected.setLastName(lastNameField.getText().trim());
        selected.setEmail(emailField.getText().trim());
        selected.setMajor(majorField.getText().trim());
        selected.setAcademicYear(yearField.getText().trim());
        try {
            store.updateStudent(selected);
            refreshTable();
            refreshGpa();
            clearForm();
        } catch (IllegalArgumentException ex) {
            showAlert(ex.getMessage());
        }
    }

    private void deleteStudent() {
        if (selected == null) {
            showAlert("Select a student to delete.");
            return;
        }
        store.deleteStudent(selected.getId());
        refreshTable();
        refreshGpa();
        clearForm();
    }

    public Parent getView() {
        return root;
    }

    private void refreshTable() {
        table.refresh();
    }

    private void refreshGpa() {
        for (Student s : store.getStudents()) {
            s.recalculateGpa(store.getGrades());
        }
        table.refresh();
    }

    private static Button button(String text, String styleClass, javafx.event.EventHandler<javafx.event.ActionEvent> onAction) {
        Button b = new Button(text);
        b.getStyleClass().add(styleClass);
        b.setOnAction(onAction);
        return b;
    }

    private void showAlert(String msg) {
        Alert a = new Alert(Alert.AlertType.ERROR, msg, ButtonType.OK);
        a.setTitle("Error");
        a.setHeaderText(null);
        a.showAndWait();
    }
}
