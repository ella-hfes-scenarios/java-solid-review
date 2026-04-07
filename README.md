# Java SOLID Principles Review

## Overview
This project contains a `UserManager` class that handles all user-related operations for a SaaS platform. While it works correctly, it violates multiple SOLID principles and is difficult to maintain and test.

## Your Task
Refactor the code to follow SOLID principles:
- **S** — Single Responsibility: Split into focused services
- **O** — Open/Closed: Use strategy pattern for user type handling
- **L** — Liskov Substitution: Fix inheritance violations
- **I** — Interface Segregation: Break large interfaces into small ones
- **D** — Dependency Inversion: Use constructor injection

Preserve all existing behavior while making the code maintainable.

## Building & Testing
```bash
mvn compile -q
mvn test -q
mvn test -q -Dtest=AllTests
```
