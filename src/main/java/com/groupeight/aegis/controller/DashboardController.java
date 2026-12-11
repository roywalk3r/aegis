package com.groupeight.aegis.controller;

import com.groupeight.aegis.model.User;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.Scene;
import javafx.scene.control.Label;

import java.io.IOException;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.format.FormatStyle;

public final class DashboardController {
    @FXML private Label greeting;
    @FXML private Label fullName;
    @FXML private Label username;
    @FXML private Label memberSince;

    void setAccount(User.Account account) {
        greeting.setText("Welcome, " + account.firstName());
        fullName.setText(account.firstName() + " " + account.lastName());
        username.setText(account.username());
        memberSince.setText(DateTimeFormatter.ofLocalizedDate(FormatStyle.LONG)
                .withZone(ZoneId.systemDefault()).format(account.createdAt()));
    }

    @FXML
    private void signOut(ActionEvent event) throws IOException {
        var login = new Scene(AegisController.view("auth-view.fxml").load());
        AegisController.showScene(AegisController.stage(event), login, "Aegis Login", false);
    }
}
