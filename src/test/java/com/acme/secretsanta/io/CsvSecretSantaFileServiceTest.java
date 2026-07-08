package com.acme.secretsanta.io;

import com.acme.secretsanta.domain.Employee;
import com.acme.secretsanta.domain.SecretSantaAssignment;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

class CsvSecretSantaFileServiceTest {

    private final CsvSecretSantaFileService service = new CsvSecretSantaFileService();

    @TempDir
    Path tempDir;

    @Test
    void readsEmployeesAndPreviousAssignments() throws Exception {
        Path employees = tempDir.resolve("employees.csv");
        Files.writeString(employees, """
                Employee_Name,Employee_EmailID
                A,a@acme.com
                B,b@acme.com
                """);

        Path previous = tempDir.resolve("previous.csv");
        Files.writeString(previous, """
                Employee_Name,Employee_EmailID,Secret_Child_Name,Secret_Child_EmailID
                A,a@acme.com,B,b@acme.com
                """);

        assertThat(service.readEmployees(employees))
                .containsExactly(new Employee("A", "a@acme.com"), new Employee("B", "b@acme.com"));
        assertThat(service.readPreviousAssignments(previous))
                .isEqualTo(Map.of("a@acme.com", "b@acme.com"));
    }

    @Test
    void writesAssignmentsWithExpectedHeaders() throws Exception {
        Path output = tempDir.resolve("assignments.csv");
        List<SecretSantaAssignment> assignments = List.of(
                new SecretSantaAssignment(new Employee("A", "a@acme.com"), new Employee("B", "b@acme.com"))
        );

        service.writeAssignments(output, assignments);

        assertThat(Files.readString(output)).contains(
                "Employee_Name,Employee_EmailID,Secret_Child_Name,Secret_Child_EmailID",
                "A,a@acme.com,B,b@acme.com"
        );
    }
}
