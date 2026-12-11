package com.groupeight.aegis.controller;

import com.groupeight.aegis.model.User;
import javafx.concurrent.Task;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import java.io.IOException;
import java.sql.SQLException;
import java.util.concurrent.Callable;
import java.util.function.Consumer;

public class AegisController {
    @FXML private TextField loginUsername;
    @FXML private RevealablePasswordField loginPassword;
    @FXML private TextField firstName;
    @FXML private TextField lastName;
    @FXML private TextField username;
    @FXML private RevealablePasswordField password;
    @FXML private RevealablePasswordField confirmPassword;

    @FXML
    private void login(ActionEvent event) {
        if (loginUsername.getText().isBlank() || loginPassword.getText().isBlank()) {
            showDialog(event, Alert.AlertType.WARNING, "Missing details",
                    "Please enter your username and password.");
            return;
        }
        String name = loginUsername.getText().strip();
        String enteredPassword = loginPassword.getText();
        runAuthTask(event, "Signing in…", "Login failed", () -> User.signIn(name, enteredPassword), account -> {
            loginPassword.clear();
            if (account.isPresent()) {
                try {
                    var loader = view("dashboard-view.fxml");
                    var dashboard = new Scene(loader.load());
                    loader.<DashboardController>getController().setAccount(account.get());
                    showScene(stage(event), dashboard, "Aegis Dashboard", true);
                } catch (IOException e) {
                    System.err.println("Could not load the dashboard: " + e.getClass().getSimpleName());
                    showDialog(event, Alert.AlertType.ERROR, "Dashboard unavailable",
                            "Could not open the dashboard. Try signing in again.");
                }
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

        runAuthTask(event, "Creating account…", "Registration failed",
                () -> User.registerUser(name, first, last, enteredPassword),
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

    private <T> void runAuthTask(ActionEvent event, String pending, String failureTitle,
                                 Callable<T> action, Consumer<T> onResult) {
        var button = (Button) event.getSource();
        var scene = button.getScene();
        String buttonText = button.getText();
        button.setDisable(true);
        button.setText(pending);

        var task = new Task<T>() {
            @Override
            protected T call() throws Exception {
                return action.call();
            }
        };
        task.setOnSucceeded(e -> {
            button.setText(buttonText);
            button.setDisable(false);
            if (scene.getWindow() != null && scene.getWindow().isShowing()) {
                onResult.accept(task.getValue());
            }
        });
        task.setOnFailed(e -> {
            button.setText(buttonText);
            button.setDisable(false);
            Throwable failure = task.getException();
            String sqlState = failure instanceof SQLException sql ? sql.getSQLState() : null;
            System.err.println(failureTitle + " (" + failure.getClass().getSimpleName()
                    + (sqlState == null ? "" : ", SQLSTATE " + sqlState) + ")");
            if (scene.getWindow() != null && scene.getWindow().isShowing()) {
                String message = "Could not complete the request. Check your database connection and try again.";
                if ("42P01".equals(sqlState) || "42S02".equals(sqlState)) {
                    message = "The users table is missing. Check DATABASE_URL and see Database setup in the README.";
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
        showScene(stage(event), new Scene(view("auth-view.fxml").load()), "Aegis Login", false);
    }

    @FXML
    private void showRegistration(ActionEvent event) throws IOException {
        showScene(stage(event), new Scene(view("registration-view.fxml").load()), "Aegis Registration", false);
    }

    static FXMLLoader view(String filename) {
        return new FXMLLoader(AegisController.class.getResource("/com/groupeight/aegis/" + filename));
    }

    static Stage stage(ActionEvent event) {
        return (Stage) ((Node) event.getSource()).getScene().getWindow();
    }

    static void showScene(Stage stage, Scene scene, String title, boolean resizable) {
        stage.setMinWidth(resizable ? 590 : 0);
        stage.setMinHeight(resizable ? 450 : 0);
        if (!resizable) {
            stage.setMaximized(false);
        }
        stage.setResizable(resizable);
        stage.setTitle(title);
        stage.setScene(scene);
        stage.sizeToScene();
        stage.centerOnScreen();
    }

    @FXML
    private void closeWindow(ActionEvent event) {
        ((Node) event.getSource()).getScene().getWindow().hide();
    }
}
