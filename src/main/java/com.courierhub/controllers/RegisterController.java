package com.courierhub.controllers;

import com.courierhub.Main;
import com.courierhub.services.UserService;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * RegisterController - Handles new user registration
 */
public class RegisterController {
    private static final Logger logger = LoggerFactory.getLogger(RegisterController.class);
    private final UserService userService = new UserService();
    
    @FXML
    private TextField usernameField;
    @FXML
    private TextField emailField;
    @FXML
    private TextField fullNameField;
    @FXML
    private TextField phoneField;
    @FXML
    private PasswordField passwordField;
    @FXML
    private PasswordField confirmPasswordField;
    
    /**
     * Handle registration action
     */
    @FXML
    private void handleRegister() {
        String username = usernameField.getText().trim();
        String email = emailField.getText().trim();
        String fullName = fullNameField.getText().trim();
        String password = passwordField.getText();
        String confirmPassword = confirmPasswordField.getText();
        
        // Validation
        if (username.isEmpty() || email.isEmpty() || fullName.isEmpty() || password.isEmpty()) {
            showAlert(Alert.AlertType.WARNING, "Validation Error", "Please fill all required fields");
            return;
        }
        
        if (!password.equals(confirmPassword)) {
            showAlert(Alert.AlertType.WARNING, "Validation Error", "Passwords do not match");
            return;
        }
        
        if (password.length() < 6) {
            showAlert(Alert.AlertType.WARNING, "Validation Error", "Password must be at least 6 characters");
            return;
        }
        
        if (!email.contains("@")) {
            showAlert(Alert.AlertType.WARNING, "Validation Error", "Please enter a valid email");
            return;
        }
        
        // Register user
        if (userService.registerUser(username, email, password, fullName)) {
            showAlert(Alert.AlertType.INFORMATION, "Success", "Account created successfully! Please login.");
            logger.info("New user registered: " + username);
            Main.loadScene("/views/LoginView.fxml", "Login");
        } else {
            showAlert(Alert.AlertType.ERROR, "Registration Failed", "Username or email already exists");
            logger.warn("Registration failed for user: " + username);
        }
    }
    
    /**
     * Navigate back to login
     */
    @FXML
    private void handleBackToLogin() {
        Main.loadScene("/views/LoginView.fxml", "Login");
    }
    
    /**
     * Show alert dialog
     */
    private void showAlert(Alert.AlertType type, String title, String message) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
