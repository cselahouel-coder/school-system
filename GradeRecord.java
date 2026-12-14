package com.school.model;

import javafx.beans.property.DoubleProperty;
import javafx.beans.property.SimpleDoubleProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;

public class GradeRecord {
    private final StringProperty studentId;
    private final StringProperty studentName;
    private final StringProperty subject;
    private final DoubleProperty examScore;
    private final DoubleProperty labScore;
    private final DoubleProperty finalGrade;
    private final StringProperty status;

    public GradeRecord(String studentId, String studentName, String subject, double examScore, double labScore) {
        this.studentId = new SimpleStringProperty(this, "studentId", studentId);
        this.studentName = new SimpleStringProperty(this, "studentName", studentName);
        this.subject = new SimpleStringProperty(this, "subject", subject);
        this.examScore = new SimpleDoubleProperty(this, "examScore", clamp(examScore));
        this.labScore = new SimpleDoubleProperty(this, "labScore", clamp(labScore));
        this.finalGrade = new SimpleDoubleProperty(this, "finalGrade", 0.0);
        this.status = new SimpleStringProperty(this, "status", "");
        recompute();
        this.examScore.addListener((obs, oldv, newv) -> recompute());
        this.labScore.addListener((obs, oldv, newv) -> recompute());
    }

    private static double clamp(double v) {
        if (v < 0) return 0;
        if (v > 20) return 20;
        return v;
    }

    private void recompute() {
        double average = (examScore.get() + labScore.get()) / 2.0;
        finalGrade.set(Math.round(average * 100.0) / 100.0);
        status.set(average >= 10.0 ? "Passed" : "Failed");
    }

    public final String getStudentId() {
        return studentId.get();
    }

    public final void setStudentId(String value) {
        studentId.set(value);
    }

    public final StringProperty studentIdProperty() {
        return studentId;
    }

    public final String getStudentName() {
        return studentName.get();
    }

    public final void setStudentName(String value) {
        studentName.set(value);
    }

    public final StringProperty studentNameProperty() {
        return studentName;
    }

    public final String getSubject() {
        return subject.get();
    }

    public final void setSubject(String value) {
        subject.set(value);
    }

    public final StringProperty subjectProperty() {
        return subject;
    }

    public final double getExamScore() {
        return examScore.get();
    }

    public final void setExamScore(double value) {
        examScore.set(clamp(value));
    }

    public final DoubleProperty examScoreProperty() {
        return examScore;
    }

    public final double getLabScore() {
        return labScore.get();
    }

    public final void setLabScore(double value) {
        labScore.set(clamp(value));
    }

    public final DoubleProperty labScoreProperty() {
        return labScore;
    }

    public final double getFinalGrade() {
        return finalGrade.get();
    }

    public final DoubleProperty finalGradeProperty() {
        return finalGrade;
    }

    public final String getStatus() {
        return status.get();
    }

    public final StringProperty statusProperty() {
        return status;
    }

    @Override
    public String toString() {
        return studentName.get() + " - " + subject.get() + " = " + getFinalGrade() + " (" + getStatus() + ")";
    }
}
