package com.school;

import com.school.ui.DashboardView;
import com.school.ui.LoginView;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;

public class MainApp extends Application {
    private Stage stage;
    private StackPane root;

    @Override
    public void start(Stage primaryStage) {
        this.stage = primaryStage;
        this.root = new StackPane();
        this.root.getStyleClass().add("root");

        Scene scene = new Scene(root, 1100, 700);
        scene.getStylesheets().add(getClass().getResource("/styles/theme.css").toExternalForm());

        stage.setTitle("School Management System");
        stage.setScene(scene);
        stage.setMinWidth(900);
        stage.setMinHeight(600);
        stage.show();

        showLogin();
    }

    void showLogin() {
        LoginView login = new LoginView(this::showDashboard);
        root.getChildren().setAll(login.getView());
    }

    void showDashboard() {
        DashboardView dashboard = new DashboardView(this::showLogin);
        root.getChildren().setAll(dashboard.getView());
    }

    public static void main(String[] args) {
        launch(args);
    }
}
