package com.groupeight.aegisfx;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;

public class AuthController {
    @FXML
    private void showRegistration(ActionEvent event) throws IOException {
        var owner = ((Node) event.getSource()).getScene().getWindow();
        var loader = new FXMLLoader(getClass().getResource("registration-view.fxml"));
        var registration = new Stage();
        registration.initOwner(owner);
        registration.initModality(Modality.WINDOW_MODAL);
        registration.setTitle("User Registration");
        registration.setScene(new Scene(loader.load()));
        registration.setResizable(false);
        registration.show();
    }

    @FXML
    private void closeWindow(ActionEvent event) {
        ((Node) event.getSource()).getScene().getWindow().hide();
    }
}
