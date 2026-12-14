package com.school.ui;

import com.school.model.GradeRecord;
import com.school.model.Student;
import com.school.service.SchoolDataStore;
import javafx.beans.value.ChangeListener;
import javafx.collections.FXCollections;
import javafx.collections.transformation.FilteredList;
import javafx.geometry.Insets;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;
import javafx.geometry.Pos;
import javafx.util.StringConverter;

public class GradeView {
    private final SchoolDataStore store = SchoolDataStore.getInstance();
    private final BorderPane root = new BorderPane();
    private final TableView<GradeRecord> table = new TableView<>();
    private final FilteredList<GradeRecord> filtered = new FilteredList<>(store.getGrades());
    private final ComboBox<Student> studentCombo = new ComboBox<>(FXCollections.observableArrayList(store.getStudents()));
    private final TextField subjectField = new TextField();
    private final TextField examField = new TextField();
    private final TextField labField = new TextField();
    private final Label previewLabel = new Label("Final: --   Status: --");
    private GradeRecord selected;

    public GradeView() {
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

        studentCombo.setPromptText("Select student");
        studentCombo.setPrefWidth(260);
        studentCombo.setConverter(new StringConverter<Student>() {
            @Override
            public String toString(Student s) {
                return s == null ? "" : s.getId() + " - " + s.getFirstName() + " " + s.getLastName();
            }

            @Override
            public Student fromString(String s) {
                return null;
            }
        });

        form.add(new Label("Student"), 0, 0);
        form.add(studentCombo, 1, 0);
        form.add(new Label("Subject"), 0, 1);
        form.add(subjectField, 1, 1);
        form.add(new Label("Exam (0-20)"), 0, 2);
        form.add(examField, 1, 2);
        form.add(new Label("Lab (0-20)"), 0, 3);
        form.add(labField, 1, 3);

        subjectField.setPrefWidth(170);
        examField.setPrefWidth(100);
        labField.setPrefWidth(100);

        Button addBtn = button("Add", "btn-primary", e -> addGrade());
        Button updateBtn = button("Update", "btn-primary", e -> updateGrade());
        Button deleteBtn = button("Delete", "btn-danger", e -> deleteGrade());
        Button clearBtn = button("Clear", "btn-outline", e -> clearForm());
        HBox buttons = new HBox(10, addBtn, updateBtn, deleteBtn, clearBtn);

        ChangeListener<String> previewListener = (o, oldV, newV) -> updatePreview();
        examField.textProperty().addListener(previewListener);
        labField.textProperty().addListener(previewListener);

        VBox top = new VBox(12, form, buttons, previewLabel);
        top.setPadding(new Insets(0, 0, 16, 0));
        return top;
    }

    private Parent buildTable() {
        TableColumn<GradeRecord, String> idCol = new TableColumn<>("Student ID");
        idCol.setCellValueFactory(new PropertyValueFactory<>("studentId"));
        TableColumn<GradeRecord, String> nameCol = new TableColumn<>("Student Name");
        nameCol.setCellValueFactory(new PropertyValueFactory<>("studentName"));
        TableColumn<GradeRecord, String> subjCol = new TableColumn<>("Subject");
        subjCol.setCellValueFactory(new PropertyValueFactory<>("subject"));
        TableColumn<GradeRecord, Number> examCol = new TableColumn<>("Exam");
        examCol.setCellValueFactory(new PropertyValueFactory<>("examScore"));
        TableColumn<GradeRecord, Number> labCol = new TableColumn<>("Lab");
        labCol.setCellValueFactory(new PropertyValueFactory<>("labScore"));
        TableColumn<GradeRecord, Number> finalCol = new TableColumn<>("Final");
        finalCol.setCellValueFactory(new PropertyValueFactory<>("finalGrade"));
        TableColumn<GradeRecord, String> statusCol = new TableColumn<>("Status");
        statusCol.setCellValueFactory(new PropertyValueFactory<>("status"));

        table.setItems(filtered);
        table.getColumns().addAll(idCol, nameCol, subjCol, examCol, labCol, finalCol, statusCol);
        table.setPrefHeight(420);

        table.getSelectionModel().selectedItemProperty().addListener((obs, old, sel) -> {
            selected = sel;
            if (sel != null) {
                populateForm(sel);
            }
        });

        return table;
    }

    private void updatePreview() {
        double ex = parseScoreLenient(examField.getText());
        double la = parseScoreLenient(labField.getText());
        double avg = (ex + la) / 2.0;
        previewLabel.setText(String.format("Final: %.2f   Status: %s", avg, avg >= 10.0 ? "Passed" : "Failed"));
    }

    private static double parseScoreLenient(String s) {
        try {
            return Double.parseDouble(s == null ? "" : s.trim());
        } catch (NumberFormatException e) {
            return 0.0;
        }
    }

    private static double parseScore(String field, String label) throws IllegalArgumentException {
        try {
            double v = Double.parseDouble(field == null ? "" : field.trim());
            if (v < 0 || v > 20) {
                throw new IllegalArgumentException(label + " must be between 0 and 20.");
            }
            return v;
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(label + " must be a valid number.");
        }
    }

    private void populateForm(GradeRecord g) {
        for (Student s : studentCombo.getItems()) {
            if (s.getId().equals(g.getStudentId())) {
                studentCombo.getSelectionModel().select(s);
                break;
            }
        }
        subjectField.setText(g.getSubject());
        examField.setText(String.valueOf(g.getExamScore()));
        labField.setText(String.valueOf(g.getLabScore()));
        updatePreview();
    }

    private void clearForm() {
        studentCombo.getSelectionModel().clearSelection();
        subjectField.clear();
        examField.clear();
        labField.clear();
        selected = null;
        previewLabel.setText("Final: --   Status: --");
        table.getSelectionModel().clearSelection();
    }

    private void addGrade() {
        Student s = studentCombo.getValue();
        if (s == null) {
            showAlert("Select a student.");
            return;
        }
        if (subjectField.getText().isBlank()) {
            showAlert("Subject is required.");
            return;
        }
        double ex, la;
        try {
            ex = parseScore(examField.getText(), "Exam");
            la = parseScore(labField.getText(), "Lab");
        } catch (IllegalArgumentException ex2) {
            showAlert(ex2.getMessage());
            return;
        }
        GradeRecord g = new GradeRecord(s.getId(), s.getFirstName() + " " + s.getLastName(),
                subjectField.getText().trim(), ex, la);
        store.addGrade(g);
        refreshTable();
        clearForm();
    }

    private void updateGrade() {
        if (selected == null) {
            showAlert("Select a grade to update.");
            return;
        }
        Student s = studentCombo.getValue();
        if (s == null) {
            showAlert("Select a student.");
            return;
        }
        double ex, la;
        try {
            ex = parseScore(examField.getText(), "Exam");
            la = parseScore(labField.getText(), "Lab");
        } catch (IllegalArgumentException ex2) {
            showAlert(ex2.getMessage());
            return;
        }
        selected.setStudentId(s.getId());
        selected.setStudentName(s.getFirstName() + " " + s.getLastName());
        selected.setSubject(subjectField.getText().trim());
        selected.setExamScore(ex);
        selected.setLabScore(la);
        try {
            store.updateGrade(selected);
            refreshTable();
            clearForm();
        } catch (IllegalArgumentException ex2) {
            showAlert(ex2.getMessage());
        }
    }

    private void deleteGrade() {
        if (selected == null) {
            showAlert("Select a grade to delete.");
            return;
        }
        store.deleteGrade(selected.getStudentId(), selected.getSubject());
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
