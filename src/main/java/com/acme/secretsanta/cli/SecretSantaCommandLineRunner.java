package com.acme.secretsanta.cli;

import com.acme.secretsanta.domain.SecretSantaAssignment;
import com.acme.secretsanta.exception.SecretSantaException;
import com.acme.secretsanta.io.CsvSecretSantaFileService;
import com.acme.secretsanta.service.SecretSantaAssignmentService;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

import java.nio.file.Path;
import java.util.List;
import java.util.OptionalLong;

@Component
public class SecretSantaCommandLineRunner implements ApplicationRunner {

    private final CsvSecretSantaFileService fileService;
    private final SecretSantaAssignmentService assignmentService;

    public SecretSantaCommandLineRunner(
            CsvSecretSantaFileService fileService,
            SecretSantaAssignmentService assignmentService
    ) {
        this.fileService = fileService;
        this.assignmentService = assignmentService;
    }

    @Override
    public void run(ApplicationArguments args) {
        if (!args.containsOption("employees") || !args.containsOption("output")) {
            throw new SecretSantaException("""
                    Missing required arguments.
                    Usage: --employees=<employees.csv> [--previous=<previous.csv>] --output=<assignments.csv> [--seed=<number>]
                    """);
        }

        Path employeesPath = Path.of(requiredValue(args, "employees"));
        Path previousPath = args.containsOption("previous") ? Path.of(requiredValue(args, "previous")) : null;
        Path outputPath = Path.of(requiredValue(args, "output"));
        OptionalLong seed = parseSeed(args);

        List<SecretSantaAssignment> assignments = assignmentService.generateAssignments(
                fileService.readEmployees(employeesPath),
                fileService.readPreviousAssignments(previousPath),
                seed
        );
        fileService.writeAssignments(outputPath, assignments);

        System.out.printf("Generated %d Secret Santa assignments at %s%n", assignments.size(), outputPath.toAbsolutePath());
    }

    private String requiredValue(ApplicationArguments args, String optionName) {
        List<String> values = args.getOptionValues(optionName);
        if (values == null || values.isEmpty() || values.get(0).isBlank()) {
            throw new SecretSantaException("Missing value for --" + optionName);
        }
        return values.get(0);
    }

    private OptionalLong parseSeed(ApplicationArguments args) {
        if (!args.containsOption("seed")) {
            return OptionalLong.empty();
        }

        try {
            return OptionalLong.of(Long.parseLong(requiredValue(args, "seed")));
        } catch (NumberFormatException exception) {
            throw new SecretSantaException("--seed must be a valid long number", exception);
        }
    }
}
