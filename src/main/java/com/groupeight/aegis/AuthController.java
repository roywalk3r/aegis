package com.groupeight.aegis;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

public class AuthController {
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
