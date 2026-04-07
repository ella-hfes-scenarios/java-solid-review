package com.ella.hfes.solid;

/**
 * Admin user with special privileges.
 * Note: Admins cannot be deleted or have subscriptions cancelled.
 */
public class AdminUser extends User {

    public AdminUser(String id, String name, String email) {
        super(id, name, email, "admin");
    }

    /**
     * Admins cannot have their profile deleted.
     * This violates the parent's contract — callers expect delete to work.
     */
    public void preventDeletion() {
        // Admin-specific: this flag is checked in UserManager
    }
}
