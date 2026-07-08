package com.acme.secretsanta.service;

import com.acme.secretsanta.domain.Employee;
import com.acme.secretsanta.domain.SecretSantaAssignment;
import com.acme.secretsanta.exception.SecretSantaException;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;
import java.util.OptionalLong;
import java.util.Set;
import java.util.stream.Collectors;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class SecretSantaAssignmentServiceTest {

    private final SecretSantaAssignmentService service = new SecretSantaAssignmentService();

    @Test
    void generatesOneToOneAssignmentsWithoutSelfAssignments() {
        List<Employee> employees = employees();

        List<SecretSantaAssignment> assignments = service.generateAssignments(employees, Map.of(), OptionalLong.of(7));

        assertThat(assignments).hasSize(employees.size());
        assertThat(assignments).allSatisfy(assignment ->
                assertThat(assignment.secretChild().email()).isNotEqualTo(assignment.employee().email()));

        Set<String> assignedChildren = assignments.stream()
                .map(assignment -> assignment.secretChild().email())
                .collect(Collectors.toSet());
        assertThat(assignedChildren).hasSize(employees.size());
    }

    @Test
    void avoidsPreviousYearAssignments() {
        List<Employee> employees = employees();
        Map<String, String> previousAssignments = Map.of(
                "a@acme.com", "b@acme.com",
                "b@acme.com", "c@acme.com",
                "c@acme.com", "d@acme.com",
                "d@acme.com", "a@acme.com"
        );

        List<SecretSantaAssignment> assignments = service.generateAssignments(employees, previousAssignments, OptionalLong.of(11));

        assertThat(assignments).allSatisfy(assignment ->
                assertThat(assignment.secretChild().email()).isNotEqualTo(previousAssignments.get(assignment.employee().email())));
    }

    @Test
    void rejectsDuplicateEmployeeEmails() {
        List<Employee> employees = List.of(
                new Employee("A", "a@acme.com"),
                new Employee("A Duplicate", "a@acme.com")
        );

        assertThatThrownBy(() -> service.generateAssignments(employees, Map.of(), OptionalLong.of(1)))
                .isInstanceOf(SecretSantaException.class)
                .hasMessageContaining("Duplicate employee email");
    }

    @Test
    void rejectsImpossibleAssignmentSet() {
        List<Employee> employees = List.of(
                new Employee("A", "a@acme.com"),
                new Employee("B", "b@acme.com")
        );
        Map<String, String> previousAssignments = Map.of(
                "a@acme.com", "b@acme.com",
                "b@acme.com", "a@acme.com"
        );

        assertThatThrownBy(() -> service.generateAssignments(employees, previousAssignments, OptionalLong.of(1)))
                .isInstanceOf(SecretSantaException.class)
                .hasMessageContaining("No eligible secret children");
    }

    private List<Employee> employees() {
        return List.of(
                new Employee("A", "a@acme.com"),
                new Employee("B", "b@acme.com"),
                new Employee("C", "c@acme.com"),
                new Employee("D", "d@acme.com")
        );
    }
}
