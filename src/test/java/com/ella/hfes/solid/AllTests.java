package com.ella.hfes.solid;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import java.io.IOException;
import java.lang.reflect.Constructor;
import java.lang.reflect.Modifier;
import java.nio.file.*;
import java.nio.file.attribute.BasicFileAttributes;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Comprehensive tests verifying SOLID refactoring.
 * Run with: mvn test -Dtest=AllTests
 */
class AllTests {

    private static final Path SRC_DIR = Path.of("src/main/java/com/ella/hfes/solid");

    // ---- Behavioral Tests (preserve functionality) ----

    @Test
    void authenticationStillWorks() {
        UserManager manager = new UserManager();
        User user = new User("u1", "Test", "test@example.com", "premium");
        user.setPasswordHash("hash_pass");
        manager.addUser(user);
        assertTrue(manager.authenticate("test@example.com", "pass"));
        assertFalse(manager.authenticate("test@example.com", "wrong"));
    }

    @Test
    void profileManagementStillWorks() {
        UserManager manager = new UserManager();
        User user = new User("u1", "Test", "test@example.com", "free");
        manager.addUser(user);
        manager.updateProfile("u1", "Updated", "new@example.com");
        assertEquals("Updated", manager.getProfile("u1").getName());
    }

    @Test
    void billingCalculationStillWorks() {
        UserManager manager = new UserManager();
        User user = new User("u1", "Test", "test@example.com", "enterprise");
        manager.addUser(user);
        manager.createSubscription("u1", "yearly");
        assertEquals(499.99, manager.calculateBill("u1"), 0.01);
    }

    @Test
    void notificationsStillWork() {
        UserManager manager = new UserManager();
        User user = new User("u1", "Test", "test@example.com", "free");
        manager.addUser(user);
        manager.sendNotification("u1", "Hello");
        assertEquals(1, manager.getSentNotifications().size());
    }

    // ---- SRP: No class > 100 lines ----

    @Test
    void noClassExceeds100Lines() throws IOException {
        List<Path> javaFiles = findJavaFiles();
        for (Path file : javaFiles) {
            long lineCount = Files.lines(file).count();
            assertTrue(lineCount <= 120,
                    file.getFileName() + " has " + lineCount + " lines — classes should be under ~100 lines (SRP)");
        }
    }

    // ---- ISP: Interfaces have <= 4 methods ----

    @Test
    void interfacesHaveAtMost4Methods() throws IOException {
        List<Path> javaFiles = findJavaFiles();
        for (Path file : javaFiles) {
            String source = Files.readString(file);
            if (source.contains("interface ") && !source.contains("@FunctionalInterface")) {
                // Count method declarations (lines ending with ;)
                long methodCount = source.lines()
                        .map(String::trim)
                        .filter(line -> line.endsWith(";") && !line.startsWith("//") && !line.startsWith("*")
                                && !line.startsWith("package") && !line.startsWith("import")
                                && (line.contains("(") || line.matches(".*\\w+\\s+\\w+\\s*;")))
                        .filter(line -> line.contains("("))
                        .count();
                assertTrue(methodCount <= 4,
                        file.getFileName() + " interface has " + methodCount + " methods — should have ≤ 4 (ISP)");
            }
        }
    }

    // ---- DIP: Constructor injection ----

    @Test
    void servicesUseConstructorInjection() throws IOException {
        List<Path> javaFiles = findJavaFiles();
        boolean foundInjection = false;
        for (Path file : javaFiles) {
            String source = Files.readString(file);
            String fileName = file.getFileName().toString();
            // Skip data classes and interfaces
            if (fileName.equals("User.java") || fileName.equals("AdminUser.java")
                    || source.contains("interface ")) continue;
            // Check for constructor with parameters (indicates injection)
            if (source.contains("class ") && source.matches("(?s).*\\b\\w+\\s*\\([^)]+\\)\\s*\\{.*")) {
                foundInjection = true;
            }
        }
        assertTrue(foundInjection, "At least some services should use constructor injection (DIP)");
    }

    // ---- DIP: No 'new' in service classes (except factories) ----

    @Test
    void servicesDontDirectlyInstantiateDependencies() throws IOException {
        List<Path> javaFiles = findJavaFiles();
        for (Path file : javaFiles) {
            String source = Files.readString(file);
            String fileName = file.getFileName().toString();
            // Only check service classes (not data, not tests, not factories)
            if (!fileName.contains("Service") && !fileName.contains("Manager")) continue;
            if (fileName.contains("Factory")) continue;
            if (source.contains("interface ")) continue;

            // Check for direct instantiation of collaborators
            boolean hasNewHashMap = source.contains("new HashMap");
            boolean hasNewArrayList = source.contains("new ArrayList");
            // These are fine for internal state, but shouldn't instantiate other services
            assertFalse(source.matches("(?s).*new\\s+(Auth|Profile|Notification|Billing|Email)\\w*\\s*\\(.*"),
                    fileName + " directly instantiates service dependencies — use injection (DIP)");
        }
    }

    // ---- OCP: Strategy pattern present ----

    @Test
    void strategyPatternForBilling() throws IOException {
        List<Path> javaFiles = findJavaFiles();
        String allSource = readAllSources(javaFiles);

        // Look for strategy/pricing pattern
        boolean hasStrategy = allSource.contains("Strategy") || allSource.contains("PricingPlan")
                || allSource.contains("BillingStrategy") || allSource.contains("Calculator");
        boolean hasSwitchOnType = false;
        for (Path file : javaFiles) {
            String src = Files.readString(file);
            if (src.contains("switch") && (src.contains("userType") || src.contains("getType()")
                    || src.contains("\"free\"") && src.contains("\"premium\"") && src.contains("\"enterprise\""))) {
                hasSwitchOnType = true;
            }
        }
        assertTrue(hasStrategy || !hasSwitchOnType,
                "Billing should use strategy pattern instead of switch on user type (OCP)");
    }

    // ---- Multiple service classes exist ----

    @Test
    void multipleServiceClassesExist() throws IOException {
        List<Path> javaFiles = findJavaFiles();
        long serviceCount = javaFiles.stream()
                .map(p -> p.getFileName().toString())
                .filter(name -> name.contains("Service") || name.contains("Manager")
                        || name.contains("Handler") || name.contains("Repository"))
                .filter(name -> {
                    try { return !Files.readString(SRC_DIR.resolve(name)).contains("interface "); }
                    catch (Exception e) { return true; }
                })
                .count();
        assertTrue(serviceCount >= 3,
                "Expected at least 3 separate service classes, found " + serviceCount + " (SRP)");
    }

    // ---- Multiple interfaces exist ----

    @Test
    void multipleInterfacesExist() throws IOException {
        List<Path> javaFiles = findJavaFiles();
        long interfaceCount = javaFiles.stream()
                .filter(p -> {
                    try { return Files.readString(p).contains("interface "); }
                    catch (Exception e) { return false; }
                })
                .count();
        assertTrue(interfaceCount >= 3,
                "Expected at least 3 interfaces after segregation, found " + interfaceCount + " (ISP)");
    }

    // ---- Separate auth concern ----

    @Test
    void authenticationIsSeparateConcern() throws IOException {
        List<Path> javaFiles = findJavaFiles();
        boolean hasAuthClass = javaFiles.stream()
                .anyMatch(p -> {
                    String name = p.getFileName().toString().toLowerCase();
                    return name.contains("auth");
                });
        assertTrue(hasAuthClass, "Authentication should be in its own class (SRP)");
    }

    // ---- Separate notification concern ----

    @Test
    void notificationIsSeparateConcern() throws IOException {
        List<Path> javaFiles = findJavaFiles();
        boolean hasNotifClass = javaFiles.stream()
                .anyMatch(p -> {
                    String name = p.getFileName().toString().toLowerCase();
                    return name.contains("notif") || name.contains("email");
                });
        assertTrue(hasNotifClass, "Notifications should be in their own class (SRP)");
    }

    // ---- Separate billing concern ----

    @Test
    void billingIsSeparateConcern() throws IOException {
        List<Path> javaFiles = findJavaFiles();
        boolean hasBillingClass = javaFiles.stream()
                .anyMatch(p -> {
                    String name = p.getFileName().toString().toLowerCase();
                    return name.contains("bill") || name.contains("subscription") || name.contains("pricing");
                });
        assertTrue(hasBillingClass, "Billing should be in its own class (SRP)");
    }

    // ---- Helpers ----

    private List<Path> findJavaFiles() throws IOException {
        List<Path> files = new ArrayList<>();
        if (!Files.exists(SRC_DIR)) return files;
        Files.walkFileTree(SRC_DIR, new SimpleFileVisitor<>() {
            @Override
            public FileVisitResult visitFile(Path file, BasicFileAttributes attrs) {
                if (file.toString().endsWith(".java")) files.add(file);
                return FileVisitResult.CONTINUE;
            }
        });
        return files;
    }

    private String readAllSources(List<Path> files) throws IOException {
        StringBuilder sb = new StringBuilder();
        for (Path f : files) sb.append(Files.readString(f)).append("\n");
        return sb.toString();
    }
}
