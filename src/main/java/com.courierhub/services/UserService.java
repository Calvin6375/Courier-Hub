package com.courierhub.services;

import com.courierhub.dao.UserDAO;
import com.courierhub.models.User;
import org.mindrot.jbcrypt.BCrypt;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * UserService - Business logic for user management
 */
public class UserService {
    private static final Logger logger = LoggerFactory.getLogger(UserService.class);
    private final UserDAO userDAO;
    
    public UserService() {
        this.userDAO = new UserDAO();
    }
    
    /**
     * Register new user
     */
    public boolean registerUser(String username, String email, String password, String fullName) {
        try {
            // Check if user exists
            if (userDAO.getUserByUsername(username) != null) {
                logger.warn("Registration failed: username already exists - " + username);
                return false;
            }
            
            if (userDAO.getUserByEmail(email) != null) {
                logger.warn("Registration failed: email already exists - " + email);
                return false;
            }
            
            // Hash password
            String passwordHash = BCrypt.hashpw(password, BCrypt.gensalt());
            
            // Create user
            User user = new User(username, email, passwordHash, fullName);
            boolean result = userDAO.createUser(user);
            
            if (result) {
                logger.info("User registered successfully: " + username);
            }
            return result;
        } catch (Exception e) {
            logger.error("Error registering user", e);
            return false;
        }
    }
    
    /**
     * Authenticate user
     */
    public User authenticateUser(String username, String password) {
        try {
            User user = userDAO.getUserByUsername(username);
            
            if (user == null) {
                logger.warn("Authentication failed: user not found - " + username);
                return null;
            }
            
            // Check password
            if (BCrypt.checkpw(password, user.getPasswordHash())) {
                logger.info("User authenticated successfully: " + username);
                return user;
            } else {
                logger.warn("Authentication failed: incorrect password - " + username);
                return null;
            }
        } catch (Exception e) {
            logger.error("Error authenticating user", e);
            return null;
        }
    }
    
    /**
     * Get user by ID
     */
    public User getUserById(int userId) {
        return userDAO.getUserById(userId);
    }
    
    /**
     * Get user by username
     */
    public User getUserByUsername(String username) {
        return userDAO.getUserByUsername(username);
    }
    
    /**
     * Update user profile
     */
    public boolean updateUserProfile(int userId, String email, String fullName, 
                                     String phoneNumber, String address, String city) {
        try {
            User user = userDAO.getUserById(userId);
            if (user == null) {
                return false;
            }
            
            user.setEmail(email);
            user.setFullName(fullName);
            user.setPhoneNumber(phoneNumber);
            user.setAddress(address);
            user.setCity(city);
            
            return userDAO.updateUser(user);
        } catch (Exception e) {
            logger.error("Error updating user profile", e);
            return false;
        }
    }
    
    /**
     * Change password
     */
    public boolean changePassword(int userId, String oldPassword, String newPassword) {
        try {
            User user = userDAO.getUserById(userId);
            if (user == null) {
                return false;
            }
            
            // Verify old password
            if (!BCrypt.checkpw(oldPassword, user.getPasswordHash())) {
                logger.warn("Change password failed: incorrect old password");
                return false;
            }
            
            // Hash new password
            String newPasswordHash = BCrypt.hashpw(newPassword, BCrypt.gensalt());
            user.setPasswordHash(newPasswordHash);
            
            return userDAO.updateUser(user);
        } catch (Exception e) {
            logger.error("Error changing password", e);
            return false;
        }
    }
}
