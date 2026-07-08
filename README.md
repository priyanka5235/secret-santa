# Secret Santa Spring Boot Application


It reads a current employee CSV, optionally reads previous-year assignments, generates valid one-to-one Secret Santa assignments, and writes a new CSV.

## Rules Implemented

- An employee cannot be assigned to themselves.
- An employee cannot receive the same secret child they received in the previous year.
- Every employee gets exactly one secret child.
- Every secret child is assigned to exactly one employee.
- Invalid input, duplicate employee emails, malformed previous assignments, and impossible assignment sets are reported with clear errors.

## Project Structure

```text
src/main/java/com/acme/secretsanta
  SecretSantaApplication.java          Spring Boot entry point and CLI runner
  cli/SecretSantaCommandLineRunner.java
  domain/Employee.java
  domain/SecretSantaAssignment.java
  exception/SecretSantaException.java
  io/CsvSecretSantaFileService.java
  service/SecretSantaAssignmentService.java
```

## Input CSV

Current employees:

```csv
Employee_Name,Employee_EmailID
Hamish Murray,hamish.murray@acme.com
Layla Graham,layla.graham@acme.com
```

Previous-year assignments, optional:

```csv
Employee_Name,Employee_EmailID,Secret_Child_Name,Secret_Child_EmailID
Hamish Murray,hamish.murray@acme.com,Layla Graham,layla.graham@acme.com
```

## Output CSV

```csv
Employee_Name,Employee_EmailID,Secret_Child_Name,Secret_Child_EmailID
Hamish Murray,hamish.murray@acme.com,Matthew King,matthew.king@acme.com
```

## Run

Requires Java 17. Use the included Gradle wrapper.

```bash
./gradlew bootRun --args="--employees=data/employees.csv --output=output/secret-santa.csv"
```

With previous-year assignments:

```bash
./gradlew bootRun --args="--employees=data/employees.csv --previous=data/previous-assignments.csv --output=output/secret-santa.csv"
```


Package and run:

```bash
./gradlew clean bootJar
java -jar build/libs/secret-santa-0.0.1-SNAPSHOT.jar --employees=data/employees.csv --output=output/secret-santa.csv
```

## Test

```bash
./gradlew test
```

## Notes

- The original `Employee-List.xlsx` has been converted into `data/employees.csv` because the challenge specifies CSV input.
- The assignment algorithm models employees and secret children as a bipartite matching problem. Candidate children are shuffled, then matched while respecting self and previous-year exclusions.
