package com.pharmacy.controller;

import java.io.IOException;
import com.pharmacy.App;
import com.pharmacy.service.UserService;
import javafx.animation.PauseTransition;
import javafx.scene.control.TextField;
import javafx.scene.input.Clipboard;
import javafx.scene.input.ClipboardContent;
import javafx.scene.layout.VBox;
import javafx.scene.control.Button;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.Hyperlink;
import javafx.util.Duration;
import javafx.application.Platform;

public class PasswordResetController {

    @FXML
    private TextField usernameField;
    @FXML
    private Label errorMessageLabel;
    @FXML
    private VBox loginForm;
    @FXML
    private Button resetButton;
    @FXML
    private Hyperlink backToLoginLink;

    private UserService userService;
    private TextField passwordDisplayField;
    private Button copyButton;

    @FXML
    public void initialize() {
        userService = new UserService();
    }

    @FXML
    private void handleReset() {
        String email = usernameField.getText().trim();

        if (email.isEmpty()) {
            errorMessageLabel.setText("Email cannot be empty.");
            return;
        }

        String newPassword = userService.resetPasswordAndReturnNew(email);
        if (newPassword != null) {
            showPasswordDisplay(email, newPassword);
        } else {
            errorMessageLabel.setText("Failed to reset password. Email not found.");
        }
    }

    private void showPasswordDisplay(String email, String newPassword) {
        // Clear the current form
        VBox formContainer = (VBox) usernameField.getParent();
        formContainer.getChildren().clear();

        // Add success message
        Label successLabel = new Label("Password Reset Successful");
        successLabel.getStyleClass().add("form-title");
        successLabel.setStyle("-fx-font-size: 18px;");
        formContainer.getChildren().add(successLabel);

        // Add user email info
        Label emailLabel = new Label("Email: " + email);
        emailLabel.setStyle("-fx-padding: 10 0 20 0;");
        formContainer.getChildren().add(emailLabel);

        // Add password display field
        Label passwordLabel = new Label("Your new password:");
        formContainer.getChildren().add(passwordLabel);

        passwordDisplayField = new TextField(newPassword);
        passwordDisplayField.setEditable(false);
        passwordDisplayField.getStyleClass().add("input-field");
        passwordDisplayField.setMaxWidth(Double.MAX_VALUE);
        formContainer.getChildren().add(passwordDisplayField);

        // Add copy password button
        copyButton = new Button("Copy Password");
        copyButton.getStyleClass().add("login-button");
        copyButton.setMaxWidth(Double.MAX_VALUE);
        copyButton.setOnAction(e -> {
            final Clipboard clipboard = Clipboard.getSystemClipboard();
            final ClipboardContent content = new ClipboardContent();
            content.putString(newPassword);
            clipboard.setContent(content);
            copyButton.setText("Password Copied!");
        });
        formContainer.getChildren().add(copyButton);

        // Add note about password security
        Label noteLabel = new Label("Please change this after logging in.");
        noteLabel.setWrapText(true);
        noteLabel.setStyle("-fx-padding: 20 0 20 0;");
        formContainer.getChildren().add(noteLabel);

        // Use PauseTransition for redirection
        PauseTransition pause = new PauseTransition(Duration.seconds(4));
        pause.setOnFinished(e -> {
            Platform.runLater(() -> {
                try {
                    App.setRoot("login");
                } catch (IOException ex) {
                    errorMessageLabel.setText("Error loading login page.");
                }
            });
        });
        pause.play();

    }

    @FXML
    private void handleBackToLogin() {
        try {
            App.setRoot("login");
        } catch (IOException e) {
            errorMessageLabel.setText("Error loading login page.");
        }
    }
}
