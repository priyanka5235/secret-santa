package com.acme.secretsanta.domain;

public record SecretSantaAssignment(Employee employee, Employee secretChild) {

    public SecretSantaAssignment {
        if (employee == null) {
            throw new IllegalArgumentException("Employee is required");
        }
        if (secretChild == null) {
            throw new IllegalArgumentException("Secret child is required");
        }
    }
}
