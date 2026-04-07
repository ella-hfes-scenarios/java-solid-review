package com.ella.hfes.solid;

import java.util.List;

/**
 * Interface for all user-related operations.
 * Any implementation must provide ALL of these methods.
 */
public interface UserService {
    // Authentication
    boolean authenticate(String email, String password);
    void resetPassword(String email);
    boolean validateToken(String token);

    // Profile management
    User getProfile(String userId);
    void updateProfile(String userId, String name, String email);
    void deleteProfile(String userId);

    // Notifications
    void sendWelcomeEmail(String userId);
    void sendPasswordResetEmail(String email);
    void sendNotification(String userId, String message);

    // Billing
    void createSubscription(String userId, String plan);
    void cancelSubscription(String userId);
    double calculateBill(String userId);
}
