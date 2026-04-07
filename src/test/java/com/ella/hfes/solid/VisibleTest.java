package com.ella.hfes.solid;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class VisibleTest {

    private UserManager manager;

    @BeforeEach
    void setUp() {
        manager = new UserManager();
        User user = new User("u1", "Alice", "alice@example.com", "premium");
        user.setPasswordHash("hash_secret123");
        manager.addUser(user);
    }

    @Test
    void authenticateValidUser() {
        assertTrue(manager.authenticate("alice@example.com", "secret123"));
    }

    @Test
    void authenticateInvalidPassword() {
        assertFalse(manager.authenticate("alice@example.com", "wrong"));
    }

    @Test
    void getProfile() {
        User profile = manager.getProfile("u1");
        assertNotNull(profile);
        assertEquals("Alice", profile.getName());
    }

    @Test
    void updateProfile() {
        manager.updateProfile("u1", "Alice Updated", "alice2@example.com");
        assertEquals("Alice Updated", manager.getProfile("u1").getName());
    }

    @Test
    void sendWelcomeEmail() {
        manager.sendWelcomeEmail("u1");
        assertEquals(1, manager.getSentEmails().size());
        assertTrue(manager.getSentEmails().get(0).contains("alice@example.com"));
    }

    @Test
    void calculateBillPremiumMonthly() {
        manager.createSubscription("u1", "monthly");
        assertEquals(9.99, manager.calculateBill("u1"), 0.01);
    }

    @Test
    void deleteProfile() {
        manager.deleteProfile("u1");
        assertNull(manager.getProfile("u1"));
    }

    @Test
    void cancelSubscription() {
        manager.createSubscription("u1", "monthly");
        manager.cancelSubscription("u1");
        assertEquals(0.0, manager.calculateBill("u1"), 0.01);
    }
}
