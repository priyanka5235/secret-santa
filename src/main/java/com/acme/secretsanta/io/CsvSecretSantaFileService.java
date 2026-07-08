package com.acme.secretsanta.io;

import com.acme.secretsanta.domain.Employee;
import com.acme.secretsanta.domain.SecretSantaAssignment;
import com.acme.secretsanta.exception.SecretSantaException;
import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.csv.CSVPrinter;
import org.apache.commons.csv.CSVRecord;
import org.springframework.stereotype.Service;

import java.io.BufferedWriter;
import java.io.IOException;
import java.io.Reader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class CsvSecretSantaFileService {

    private static final String EMPLOYEE_NAME = "Employee_Name";
    private static final String EMPLOYEE_EMAIL = "Employee_EmailID";
    private static final String CHILD_NAME = "Secret_Child_Name";
    private static final String CHILD_EMAIL = "Secret_Child_EmailID";

    private static final CSVFormat EMPLOYEE_FORMAT = CSVFormat.DEFAULT.builder()
            .setHeader(EMPLOYEE_NAME, EMPLOYEE_EMAIL)
            .setSkipHeaderRecord(true)
            .setTrim(true)
            .build();

    private static final CSVFormat ASSIGNMENT_FORMAT = CSVFormat.DEFAULT.builder()
            .setHeader(EMPLOYEE_NAME, EMPLOYEE_EMAIL, CHILD_NAME, CHILD_EMAIL)
            .setSkipHeaderRecord(true)
            .setTrim(true)
            .build();

    private static final CSVFormat OUTPUT_ASSIGNMENT_FORMAT = CSVFormat.DEFAULT.builder()
            .setHeader(EMPLOYEE_NAME, EMPLOYEE_EMAIL, CHILD_NAME, CHILD_EMAIL)
            .build();

    public List<Employee> readEmployees(Path path) {
        try (Reader reader = Files.newBufferedReader(path);
             CSVParser parser = EMPLOYEE_FORMAT.parse(reader)) {
            List<Employee> employees = new ArrayList<>();
            for (CSVRecord record : parser) {
                employees.add(new Employee(record.get(EMPLOYEE_NAME), record.get(EMPLOYEE_EMAIL)));
            }
            return employees;
        } catch (IOException | IllegalArgumentException exception) {
            throw new SecretSantaException("Unable to read employees CSV: " + path, exception);
        }
    }

    public Map<String, String> readPreviousAssignments(Path path) {
        if (path == null || !Files.exists(path)) {
            return Map.of();
        }

        try (Reader reader = Files.newBufferedReader(path);
             CSVParser parser = ASSIGNMENT_FORMAT.parse(reader)) {
            Map<String, String> previousChildByEmployeeEmail = new LinkedHashMap<>();
            for (CSVRecord record : parser) {
                Employee employee = new Employee(record.get(EMPLOYEE_NAME), record.get(EMPLOYEE_EMAIL));
                Employee child = new Employee(record.get(CHILD_NAME), record.get(CHILD_EMAIL));
                previousChildByEmployeeEmail.put(employee.email(), child.email());
            }
            return previousChildByEmployeeEmail;
        } catch (IOException | IllegalArgumentException exception) {
            throw new SecretSantaException("Unable to read previous assignments CSV: " + path, exception);
        }
    }

    public void writeAssignments(Path path, List<SecretSantaAssignment> assignments) {
        try {
            Path parent = path.toAbsolutePath().getParent();
            if (parent != null) {
                Files.createDirectories(parent);
            }

            try (BufferedWriter writer = Files.newBufferedWriter(path);
                 CSVPrinter printer = new CSVPrinter(writer, OUTPUT_ASSIGNMENT_FORMAT)) {
                for (SecretSantaAssignment assignment : assignments) {
                    printer.printRecord(
                            assignment.employee().name(),
                            assignment.employee().email(),
                            assignment.secretChild().name(),
                            assignment.secretChild().email()
                    );
                }
            }
        } catch (IOException exception) {
            throw new SecretSantaException("Unable to write assignments CSV: " + path, exception);
        }
    }
}
