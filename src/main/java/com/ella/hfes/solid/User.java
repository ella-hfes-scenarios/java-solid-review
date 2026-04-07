package com.ella.hfes.solid;

/**
 * Represents a user in the system.
 */
public class User {
    private String id;
    private String name;
    private String email;
    private String passwordHash;
    private String type; // "free", "premium", "enterprise", "admin"
    private String subscriptionPlan;
    private boolean active;

    public User(String id, String name, String email, String type) {
        this.id = id;
        this.name = name;
        this.email = email;
        this.type = type;
        this.active = true;
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getPasswordHash() { return passwordHash; }
    public void setPasswordHash(String hash) { this.passwordHash = hash; }
    public String getType() { return type; }
    public void setType(String type) { this.type = type; }
    public String getSubscriptionPlan() { return subscriptionPlan; }
    public void setSubscriptionPlan(String plan) { this.subscriptionPlan = plan; }
    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }
}
