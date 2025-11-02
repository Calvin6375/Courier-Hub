package com.courierhub.controllers;

import com.courierhub.Main;
import com.courierhub.models.User;
import com.courierhub.services.UserService;
import com.courierhub.utils.SessionManager;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * LoginController - Handles user login and navigation to registration
 */
public class LoginController {
    private static final Logger logger = LoggerFactory.getLogger(LoginController.class);
    private final UserService userService = new UserService();
    
    @FXML
    private TextField usernameField;
    @FXML
    private PasswordField passwordField;
    
    /**
     * Handle login action
     */
    @FXML
    private void handleLogin() {
        String username = usernameField.getText().trim();
        String password = passwordField.getText();
        
        if (username.isEmpty() || password.isEmpty()) {
            showAlert(Alert.AlertType.WARNING, "Validation Error", "Please enter username and password");
            return;
        }
        
        User user = userService.authenticateUser(username, password);
        
        if (user != null) {
            SessionManager.getInstance().setCurrentUser(user);
            logger.info("User logged in: " + username);
            
            // Load dashboard based on user role
            if (user.isAdmin()) {
                Main.loadScene("/views/AdminDashboardView.fxml", "Admin Dashboard");
            } else {
                Main.loadScene("/views/UserDashboardView.fxml", "User Dashboard");
            }
        } else {
            showAlert(Alert.AlertType.ERROR, "Login Failed", "Invalid username or password");
            logger.warn("Login failed for user: " + username);
        }
    }
    
    /**
     * Navigate to registration screen
     */
    @FXML
    private void handleRegisterNavigation() {
        Main.loadScene("/views/RegisterView.fxml", "Register Account");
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
