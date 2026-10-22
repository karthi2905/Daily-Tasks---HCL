package com.technova.booking.model;

import java.util.Objects;

/**
 * Domain model representing enterprise users and actors.
 */
public class User extends BaseEntity<String> {

    private final String name;
    private final String email;
    private final String department;
    private final UserRole role;

    public User(String id, String name, String email, String department, UserRole role) {
        super(id);
        this.name = Objects.requireNonNull(name, "User name cannot be null");
        this.email = Objects.requireNonNull(email, "User email cannot be null");
        this.department = Objects.requireNonNull(department, "Department cannot be null");
        this.role = Objects.requireNonNull(role, "User role cannot be null");
    }

    public String getName() {
        return name;
    }

    public String getEmail() {
        return email;
    }

    public String getDepartment() {
        return department;
    }

    public UserRole getRole() {
        return role;
    }

    @Override
    public String toString() {
        return String.format("User[id=%s, name='%s', dept='%s', role=%s]", getId(), name, department, role);
    }
}
