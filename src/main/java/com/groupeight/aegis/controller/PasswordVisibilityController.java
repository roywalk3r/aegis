package com.groupeight.aegis.controller;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

public final class PasswordVisibilityController {
    @FXML private PasswordField masked;
    @FXML private TextField plain;
    @FXML private Button toggle;

    @FXML
    private void initialize() {
        plain.textProperty().bindBidirectional(masked.textProperty());
        plain.managedProperty().bind(plain.visibleProperty());
        masked.visibleProperty().bind(plain.visibleProperty().not());
        masked.managedProperty().bind(masked.visibleProperty());
        setAccessibleLabel("Password");
    }

    void setAccessibleLabel(String label) {
        masked.setAccessibleText(label);
        plain.setAccessibleText(label);
        toggle.accessibleTextProperty().bind(toggle.textProperty().concat(" ").concat(label));
    }

    @FXML
    private void toggleVisibility() {
        setRevealed(!plain.isVisible());
    }

    String getText() {
        return masked.getText();
    }

    void clear() {
        masked.clear();
        setRevealed(false);
    }

    private void setRevealed(boolean revealed) {
        plain.setVisible(revealed);
        toggle.setText(revealed ? "Hide" : "Show");
    }
}
