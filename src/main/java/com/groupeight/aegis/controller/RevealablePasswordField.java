package com.groupeight.aegis.controller;

import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.StackPane;

public final class RevealablePasswordField extends HBox {
    private final PasswordField masked = new PasswordField();
    private final TextField plain = new TextField();
    private final Button toggle = new Button("Show");

    public RevealablePasswordField() {
        setAlignment(Pos.CENTER_LEFT);
        setSpacing(8);

        plain.textProperty().bindBidirectional(masked.textProperty());
        masked.accessibleTextProperty().bind(accessibleTextProperty());
        plain.accessibleTextProperty().bind(accessibleTextProperty());

        toggle.getStyleClass().add("secondary-button");
        toggle.setMinWidth(66);
        var inputs = new StackPane(masked, plain);
        HBox.setHgrow(inputs, Priority.ALWAYS);
        getChildren().addAll(inputs, toggle);

        plain.setVisible(false);
        plain.managedProperty().bind(plain.visibleProperty());
        masked.visibleProperty().bind(plain.visibleProperty().not());
        masked.managedProperty().bind(masked.visibleProperty());
        toggle.accessibleTextProperty().bind(toggle.textProperty().concat(" ").concat(accessibleTextProperty()));
        toggle.setOnAction(event -> setRevealed(!plain.isVisible()));
    }

    public String getText() {
        return masked.getText();
    }

    public void clear() {
        masked.clear();
        setRevealed(false);
    }

    private void setRevealed(boolean revealed) {
        plain.setVisible(revealed);
        toggle.setText(revealed ? "Hide" : "Show");
    }
}
