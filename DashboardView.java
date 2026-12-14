package com.school.ui;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.text.Text;

public class DashboardView {
    private final BorderPane root;

    public DashboardView(Runnable onLogout) {
        root = new BorderPane();
        root.getStyleClass().add("root");

        HBox header = new HBox();
        header.getStyleClass().add("header-bar");
        header.setPadding(new Insets(12, 24, 12, 24));
        header.setSpacing(20);
        header.setAlignment(Pos.CENTER_LEFT);

        Text title = new Text("School Management System");
        title.getStyleClass().add("title-label");

        Label badge = new Label("admin");
        badge.getStyleClass().add("badge");

        Button logout = new Button("Logout");
        logout.getStyleClass().add("btn-danger");
        logout.setOnAction(e -> onLogout.run());

        HBox.setHgrow(title, Priority.ALWAYS);
        header.getChildren().addAll(title, badge, logout);

        TabPane tabs = new TabPane();
        tabs.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);
        tabs.getTabs().addAll(
                new Tab("Students", new StudentView().getView()),
                new Tab("Teachers", new TeacherView().getView()),
                new Tab("Grades", new GradeView().getView())
        );

        root.setTop(header);
        root.setCenter(tabs);
    }

    public Parent getView() {
        return root;
    }
}
