package com.groupeight.aegis;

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
        showDialog(event, Alert.AlertType.INFORMATION, "Login successful",
                "Welcome back, " + loginUsername.getText().strip() + "!");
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
        showDialog(event, Alert.AlertType.INFORMATION, "Registration successful",
                "Thanks for signing up, " + firstName.getText().strip() + "!");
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
        var loader = new FXMLLoader(getClass().getResource("auth-view.fxml"));
        var scene = new Scene(loader.load());
        stage.setTitle("Aegis Login");
        stage.setScene(scene);
        stage.sizeToScene();
        stage.centerOnScreen();
    }

    @FXML
    private void showRegistration(ActionEvent event) throws IOException {
        var stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
        var loader = new FXMLLoader(getClass().getResource("registration-view.fxml"));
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
