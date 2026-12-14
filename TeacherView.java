package com.school.ui;

import com.school.model.Teacher;
import com.school.service.SchoolDataStore;
import javafx.collections.transformation.FilteredList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;

public class TeacherView {
    private final SchoolDataStore store = SchoolDataStore.getInstance();
    private final BorderPane root = new BorderPane();
    private final TableView<Teacher> table = new TableView<>();
    private final FilteredList<Teacher> filtered = new FilteredList<>(store.getTeachers());
    private final TextField idField = new TextField();
    private final TextField firstNameField = new TextField();
    private final TextField lastNameField = new TextField();
    private final TextField emailField = new TextField();
    private final TextField departmentField = new TextField();
    private final TextField subjectField = new TextField();
    private final TextField searchField = new TextField();
    private Teacher selected;

    public TeacherView() {
        root.setPadding(new Insets(16));
        root.setTop(buildForm());
        root.setCenter(buildTable());
        refreshTable();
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
        addRow(form, 4, "Department", departmentField);
        addRow(form, 5, "Subject", subjectField);

        Button addBtn = button("Add", "btn-primary", e -> addTeacher());
        Button updateBtn = button("Update", "btn-primary", e -> updateTeacher());
        Button deleteBtn = button("Delete", "btn-danger", e -> deleteTeacher());
        Button clearBtn = button("Clear", "btn-outline", e -> clearForm());
        HBox buttons = new HBox(10, addBtn, updateBtn, deleteBtn, clearBtn);

        searchField.setPromptText("Search teachers...");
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
        TableColumn<Teacher, String> idCol = new TableColumn<>("ID");
        idCol.setCellValueFactory(new PropertyValueFactory<>("id"));
        TableColumn<Teacher, String> firstNameCol = new TableColumn<>("First Name");
        firstNameCol.setCellValueFactory(new PropertyValueFactory<>("firstName"));
        TableColumn<Teacher, String> lastNameCol = new TableColumn<>("Last Name");
        lastNameCol.setCellValueFactory(new PropertyValueFactory<>("lastName"));
        TableColumn<Teacher, String> emailCol = new TableColumn<>("Email");
        emailCol.setCellValueFactory(new PropertyValueFactory<>("email"));
        TableColumn<Teacher, String> deptCol = new TableColumn<>("Department");
        deptCol.setCellValueFactory(new PropertyValueFactory<>("department"));
        TableColumn<Teacher, String> subjectCol = new TableColumn<>("Subject Taught");
        subjectCol.setCellValueFactory(new PropertyValueFactory<>("subjectTaught"));

        table.setItems(filtered);
        table.getColumns().addAll(idCol, firstNameCol, lastNameCol, emailCol, deptCol, subjectCol);
        table.setPrefHeight(420);

        table.getSelectionModel().selectedItemProperty().addListener((obs, old, sel) -> {
            selected = sel;
            if (sel != null) {
                populateForm(sel);
            }
        });

        searchField.textProperty().addListener((obs, old, text) -> {
            filtered.setPredicate(t -> {
                if (text == null || text.isBlank()) {
                    return true;
                }
                String q = text.toLowerCase();
                return t.getId().toLowerCase().contains(q)
                        || t.getFirstName().toLowerCase().contains(q)
                        || t.getLastName().toLowerCase().contains(q)
                        || t.getEmail().toLowerCase().contains(q)
                        || t.getDepartment().toLowerCase().contains(q);
            });
        });

        return table;
    }

    private void populateForm(Teacher t) {
        idField.setText(t.getId());
        firstNameField.setText(t.getFirstName());
        lastNameField.setText(t.getLastName());
        emailField.setText(t.getEmail());
        departmentField.setText(t.getDepartment());
        subjectField.setText(t.getSubjectTaught());
    }

    private void clearForm() {
        idField.clear();
        firstNameField.clear();
        lastNameField.clear();
        emailField.clear();
        departmentField.clear();
        subjectField.clear();
        selected = null;
        table.getSelectionModel().clearSelection();
    }

    private void addTeacher() {
        if (idField.getText().isBlank() || firstNameField.getText().isBlank() || lastNameField.getText().isBlank()) {
            showAlert("ID, First Name and Last Name are required.");
            return;
        }
        Teacher t = new Teacher(idField.getText().trim(), firstNameField.getText().trim(),
                lastNameField.getText().trim(), emailField.getText().trim(), "",
                departmentField.getText().trim(), subjectField.getText().trim(), "");
        try {
            store.addTeacher(t);
            refreshTable();
            clearForm();
        } catch (IllegalArgumentException ex) {
            showAlert(ex.getMessage());
        }
    }

    private void updateTeacher() {
        if (selected == null) {
            showAlert("Select a teacher to update.");
            return;
        }
        selected.setFirstName(firstNameField.getText().trim());
        selected.setLastName(lastNameField.getText().trim());
        selected.setEmail(emailField.getText().trim());
        selected.setDepartment(departmentField.getText().trim());
        selected.setSubjectTaught(subjectField.getText().trim());
        try {
            store.updateTeacher(selected);
            refreshTable();
            clearForm();
        } catch (IllegalArgumentException ex) {
            showAlert(ex.getMessage());
        }
    }

    private void deleteTeacher() {
        if (selected == null) {
            showAlert("Select a teacher to delete.");
            return;
        }
        store.deleteTeacher(selected.getId());
        refreshTable();
        clearForm();
    }

    public Parent getView() {
        return root;
    }

    private void refreshTable() {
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
