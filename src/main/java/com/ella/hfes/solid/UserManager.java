package com.ella.hfes.solid;

import java.util.*;

/**
 * Manages all user operations: authentication, profiles, notifications, billing.
 *
 * THIS CLASS VIOLATES MULTIPLE SOLID PRINCIPLES — candidates should refactor it.
 */
public class UserManager implements UserService {

    // Direct dependency on concrete implementation (violates DIP)
    private final Map<String, User> userStore = new HashMap<>();
    private final List<String> sentEmails = new ArrayList<>();
    private final List<String> sentNotifications = new ArrayList<>();
    private final Map<String, String> tokens = new HashMap<>();
    private final Map<String, String> subscriptions = new HashMap<>();

    // ====== Authentication (SRP violation - mixed with other concerns) ======

    @Override
    public boolean authenticate(String email, String password) {
        for (User user : userStore.values()) {
            if (user.getEmail().equals(email) && user.isActive()) {
                // Simplified auth check
                if (("hash_" + password).equals(user.getPasswordHash())) {
                    return true;
                }
            }
        }
        return false;
    }

    @Override
    public void resetPassword(String email) {
        for (User user : userStore.values()) {
            if (user.getEmail().equals(email)) {
                String token = UUID.randomUUID().toString();
                tokens.put(token, user.getId());
                sendPasswordResetEmail(email);
                return;
            }
        }
    }

    @Override
    public boolean validateToken(String token) {
        return tokens.containsKey(token);
    }

    // ====== Profile Management (SRP violation) ======

    @Override
    public User getProfile(String userId) {
        return userStore.get(userId);
    }

    @Override
    public void updateProfile(String userId, String name, String email) {
        User user = userStore.get(userId);
        if (user != null) {
            user.setName(name);
            user.setEmail(email);
        }
    }

    @Override
    public void deleteProfile(String userId) {
        User user = userStore.get(userId);
        if (user == null) return;

        // LSP violation: special handling for AdminUser
        if (user instanceof AdminUser) {
            throw new UnsupportedOperationException("Cannot delete admin users");
        }

        user.setActive(false);
        userStore.remove(userId);
    }

    // ====== Notifications (SRP violation) ======

    @Override
    public void sendWelcomeEmail(String userId) {
        User user = userStore.get(userId);
        if (user != null) {
            sentEmails.add("Welcome email to: " + user.getEmail());
        }
    }

    @Override
    public void sendPasswordResetEmail(String email) {
        sentEmails.add("Password reset to: " + email);
    }

    @Override
    public void sendNotification(String userId, String message) {
        User user = userStore.get(userId);
        if (user != null) {
            sentNotifications.add("Notification to " + user.getEmail() + ": " + message);
        }
    }

    // ====== Billing (SRP violation) ======

    @Override
    public void createSubscription(String userId, String plan) {
        subscriptions.put(userId, plan);
        User user = userStore.get(userId);
        if (user != null) {
            user.setSubscriptionPlan(plan);
        }
    }

    @Override
    public void cancelSubscription(String userId) {
        User user = userStore.get(userId);
        // LSP violation again
        if (user instanceof AdminUser) {
            throw new UnsupportedOperationException("Cannot cancel admin subscription");
        }
        subscriptions.remove(userId);
        if (user != null) {
            user.setSubscriptionPlan(null);
        }
    }

    @Override
    public double calculateBill(String userId) {
        String plan = subscriptions.get(userId);
        if (plan == null) return 0.0;

        User user = userStore.get(userId);
        String userType = user != null ? user.getType() : "free";

        // OCP violation: switch on user type — adding a new type requires modifying this method
        switch (userType) {
            case "free":
                return 0.0;
            case "premium":
                if ("monthly".equals(plan)) return 9.99;
                if ("yearly".equals(plan)) return 99.99;
                return 0.0;
            case "enterprise":
                if ("monthly".equals(plan)) return 49.99;
                if ("yearly".equals(plan)) return 499.99;
                return 0.0;
            case "admin":
                return 0.0;
            default:
                return 0.0;
        }
    }

    // ====== Utility methods (used by tests) ======

    public void addUser(User user) {
        userStore.put(user.getId(), user);
    }

    public List<String> getSentEmails() {
        return Collections.unmodifiableList(sentEmails);
    }

    public List<String> getSentNotifications() {
        return Collections.unmodifiableList(sentNotifications);
    }
}
