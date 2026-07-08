package com.acme.secretsanta.service;

import com.acme.secretsanta.domain.Employee;
import com.acme.secretsanta.domain.SecretSantaAssignment;
import com.acme.secretsanta.exception.SecretSantaException;
import org.springframework.stereotype.Service;

import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.OptionalLong;
import java.util.Random;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class SecretSantaAssignmentService {

    public List<SecretSantaAssignment> generateAssignments(
            List<Employee> employees,
            Map<String, String> previousChildByEmployeeEmail,
            OptionalLong seed
    ) {
        validateEmployees(employees);

        Random random = seed.isPresent() ? new Random(seed.getAsLong()) : new SecureRandom();
        Map<String, List<Employee>> candidatesByEmployeeEmail = buildCandidates(employees, previousChildByEmployeeEmail, random);
        Map<String, Employee> employeeByAssignedChildEmail = new HashMap<>();
        Map<String, Employee> employeeByEmail = employees.stream()
                .collect(Collectors.toMap(Employee::email, Function.identity()));

        for (Employee employee : employees) {
            Set<String> visitedChildEmails = new HashSet<>();
            if (!match(employee, candidatesByEmployeeEmail, employeeByAssignedChildEmail, visitedChildEmails)) {
                throw new SecretSantaException("Unable to create a valid Secret Santa assignment with the provided constraints");
            }
        }

        Map<String, Employee> childByEmployeeEmail = invertAssignments(employeeByAssignedChildEmail, employeeByEmail);
        List<SecretSantaAssignment> assignments = new ArrayList<>();
        for (Employee employee : employees) {
            Employee child = childByEmployeeEmail.get(employee.email());
            if (child == null) {
                throw new SecretSantaException("Employee was not assigned a secret child: " + employee.email());
            }
            assignments.add(new SecretSantaAssignment(employee, child));
        }
        return assignments;
    }

    private Map<String, List<Employee>> buildCandidates(
            List<Employee> employees,
            Map<String, String> previousChildByEmployeeEmail,
            Random random
    ) {
        Map<String, List<Employee>> candidatesByEmployeeEmail = new LinkedHashMap<>();
        for (Employee employee : employees) {
            String previousChildEmail = previousChildByEmployeeEmail.get(employee.email());
            List<Employee> candidates = employees.stream()
                    .filter(candidate -> !candidate.sameIdentity(employee))
                    .filter(candidate -> !candidate.email().equals(previousChildEmail))
                    .collect(ArrayList::new, ArrayList::add, ArrayList::addAll);

            if (candidates.isEmpty()) {
                throw new SecretSantaException("No eligible secret children for employee: " + employee.email());
            }

            Collections.shuffle(candidates, random);
            candidatesByEmployeeEmail.put(employee.email(), candidates);
        }
        return candidatesByEmployeeEmail;
    }

    private boolean match(
            Employee employee,
            Map<String, List<Employee>> candidatesByEmployeeEmail,
            Map<String, Employee> employeeByAssignedChildEmail,
            Set<String> visitedChildEmails
    ) {
        for (Employee child : candidatesByEmployeeEmail.get(employee.email())) {
            if (!visitedChildEmails.add(child.email())) {
                continue;
            }

            Employee currentEmployeeForChild = employeeByAssignedChildEmail.get(child.email());
            if (currentEmployeeForChild == null
                    || match(currentEmployeeForChild, candidatesByEmployeeEmail, employeeByAssignedChildEmail, visitedChildEmails)) {
                employeeByAssignedChildEmail.put(child.email(), employee);
                return true;
            }
        }
        return false;
    }

    private Map<String, Employee> invertAssignments(
            Map<String, Employee> employeeByAssignedChildEmail,
            Map<String, Employee> employeeByEmail
    ) {
        Map<String, Employee> childByEmployeeEmail = new HashMap<>();
        employeeByAssignedChildEmail.forEach((childEmail, employee) -> childByEmployeeEmail.put(employee.email(), employeeByEmail.get(childEmail)));
        return childByEmployeeEmail;
    }

    private void validateEmployees(List<Employee> employees) {
        if (employees == null || employees.size() < 2) {
            throw new SecretSantaException("At least two employees are required");
        }

        Set<String> emails = new HashSet<>();
        for (Employee employee : employees) {
            if (!emails.add(employee.email())) {
                throw new SecretSantaException("Duplicate employee email found: " + employee.email());
            }
        }
    }
}
