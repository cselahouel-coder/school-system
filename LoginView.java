package com.school.ui;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.text.Text;

public class LoginView {
    private final VBox card;
    private final TextField usernameField = new TextField();
    private final PasswordField passwordField = new PasswordField();
    private final Label errorLabel = new Label();

    public LoginView(Runnable onSuccess) {
        errorLabel.setVisible(false);
        errorLabel.setManaged(false);
        errorLabel.getStyleClass().add("error-label");

        usernameField.setPromptText("Username");
        passwordField.setPromptText("Password");
        usernameField.setPrefWidth(220);
        passwordField.setPrefWidth(220);

        Button loginButton = new Button("Sign In");
        loginButton.getStyleClass().add("btn-primary");
        loginButton.setPrefWidth(220);
        loginButton.setDefaultButton(true);

        loginButton.setOnAction(e -> attemptLogin(onSuccess));

        usernameField.setOnAction(e -> passwordField.requestFocus());
        passwordField.setOnAction(e -> attemptLogin(onSuccess));

        Text demo = new Text("Demo credentials: admin / admin123");
        demo.getStyleClass().add("subtitle-label");

        VBox fields = new VBox(12, usernameField, passwordField, errorLabel, loginButton, demo);
        fields.setAlignment(Pos.CENTER);

        card = new VBox(20);
        card.getStyleClass().add("card");
        card.setAlignment(Pos.CENTER);
        card.setPadding(new Insets(32, 24, 32, 24));

        Text title = new Text("School Management");
        title.getStyleClass().add("title-label");
        Text subtitle = new Text("Please sign in to continue");
        subtitle.getStyleClass().add("subtitle-label");

        card.getChildren().addAll(title, subtitle, fields);
        card.setMaxWidth(360);
    }

    private void attemptLogin(Runnable onSuccess) {
        String user = usernameField.getText();
        String pass = passwordField.getText();
        if ("admin".equals(user) && "admin123".equals(pass)) {
            errorLabel.setVisible(false);
            errorLabel.setManaged(false);
            onSuccess.run();
        } else {
            errorLabel.setText("Invalid username or password.");
            errorLabel.setVisible(true);
            errorLabel.setManaged(true);
        }
    }

    public Parent getView() {
        return card;
    }
}
