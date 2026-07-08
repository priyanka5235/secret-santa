package com.acme.secretsanta.domain;

import java.util.Locale;
import java.util.Objects;

public record Employee(String name, String email) {

    public Employee {
        name = normalizeRequired(name, "Employee name");
        email = normalizeRequired(email, "Employee email").toLowerCase(Locale.ROOT);
    }

    private static String normalizeRequired(String value, String fieldName) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException(fieldName + " is required");
        }
        return value.trim();
    }

    public boolean sameIdentity(Employee other) {
        return other != null && Objects.equals(email, other.email);
    }
}
