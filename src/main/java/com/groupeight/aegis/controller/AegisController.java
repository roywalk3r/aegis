package com.groupeight.aegis.controller;

import com.groupeight.aegis.model.User;
import javafx.concurrent.Task;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import java.io.IOException;
import java.sql.SQLException;
import java.util.concurrent.Callable;
import java.util.function.Consumer;

public class AegisController {
    @FXML private TextField loginUsername;
    @FXML private PasswordField loginPassword;
    @FXML private TextField firstName;
    @FXML private TextField lastName;
    @FXML private TextField username;
    @FXML private PasswordField password;
    @FXML private PasswordField confirmPassword;

    @FXML
    private void login(ActionEvent event) {
        if (loginUsername.getText().isBlank() || loginPassword.getText().isBlank()) {
            showDialog(event, Alert.AlertType.WARNING, "Missing details",
                    "Please enter your username and password.");
            return;
        }
        String name = loginUsername.getText().strip();
        String enteredPassword = loginPassword.getText();
        runAuthTask(event, "Login failed", () -> User.authenticate(name, enteredPassword), authenticated -> {
            loginPassword.clear();
            if (authenticated) {
                showDialog(event, Alert.AlertType.INFORMATION,
                        "Login successful", "Welcome back, " + name + "!");
            } else {
                showDialog(event, Alert.AlertType.WARNING,
                        "Login failed", "Incorrect username or password.");
            }
        });
    }

    @FXML
    private void register(ActionEvent event) {
        if (firstName.getText().isBlank() || lastName.getText().isBlank()
                || username.getText().isBlank() || password.getText().isBlank()
                || confirmPassword.getText().isBlank()) {
            showDialog(event, Alert.AlertType.WARNING, "Missing details",
                    "Please complete all registration fields.");
            return;
        }
        if (!password.getText().equals(confirmPassword.getText())) {
            showDialog(event, Alert.AlertType.WARNING, "Passwords do not match",
                    "Please enter the same password in both password fields.");
            return;
        }
        String name = username.getText().strip();
        String first = firstName.getText().strip();
        String last = lastName.getText().strip();
        String enteredPassword = password.getText();

        runAuthTask(event, "Registration failed", () -> User.registerUser(name, first, last, enteredPassword),
                created -> {
                    if (created) {
                        password.clear();
                        confirmPassword.clear();
                        showDialog(event, Alert.AlertType.INFORMATION,
                                "Registration successful", "Thanks for signing up, " + first + "!");
                    } else {
                        showDialog(event, Alert.AlertType.WARNING,
                                "Username taken", "Choose a different username.");
                    }
                });
    }

    private void runAuthTask(ActionEvent event, String failureTitle, Callable<Boolean> action,
                             Consumer<Boolean> onResult) {
        var button = (Node) event.getSource();
        var scene = button.getScene();
        button.setDisable(true);

        var task = new Task<Boolean>() {
            @Override
            protected Boolean call() throws Exception {
                return action.call();
            }
        };
        task.setOnSucceeded(e -> {
            button.setDisable(false);
            if (scene.getWindow() != null && scene.getWindow().isShowing()) {
                onResult.accept(task.getValue());
            }
        });
        task.setOnFailed(e -> {
            button.setDisable(false);
            Throwable failure = task.getException();
            String sqlState = failure instanceof SQLException sql ? sql.getSQLState() : null;
            System.err.println(failureTitle + " (" + failure.getClass().getSimpleName()
                    + (sqlState == null ? "" : ", SQLSTATE " + sqlState) + ")");
            if (scene.getWindow() != null && scene.getWindow().isShowing()) {
                String message = "Could not complete the request. Check your database connection and try again.";
                if ("42P01".equals(sqlState)) {
                    message = "The users table is missing. Check DATABASE_URL and run database/users.sql on that database.";
                } else if (failure instanceof IllegalStateException) {
                    message = "Check that DATABASE_URL is set for Aegis.";
                }
                showDialog(event, Alert.AlertType.ERROR, failureTitle, message);
            }
        });
        Thread.ofVirtual().start(task);
    }

    private void showDialog(ActionEvent event, Alert.AlertType type, String title, String message) {
        var alert = new Alert(type);
        alert.initOwner(((Node) event.getSource()).getScene().getWindow());
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    @FXML
    private void showLogin(ActionEvent event) throws IOException {
        var stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
        var loader = new FXMLLoader(getClass().getResource("/com/groupeight/aegis/auth-view.fxml"));
        var scene = new Scene(loader.load());
        stage.setTitle("Aegis Login");
        stage.setScene(scene);
        stage.sizeToScene();
        stage.centerOnScreen();
    }

    @FXML
    private void showRegistration(ActionEvent event) throws IOException {
        var stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
        var loader = new FXMLLoader(getClass().getResource("/com/groupeight/aegis/registration-view.fxml"));
        var scene = new Scene(loader.load());
        stage.setTitle("User Registration");
        stage.setScene(scene);
        stage.sizeToScene();
        stage.centerOnScreen();
    }

    @FXML
    private void closeWindow(ActionEvent event) {
        ((Node) event.getSource()).getScene().getWindow().hide();
    }
}
