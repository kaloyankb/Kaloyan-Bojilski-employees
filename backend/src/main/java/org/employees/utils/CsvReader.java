package org.employees.utils;

import org.employees.model.EmployeeTimeInProject;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class CsvReader {

    private static final List<DateTimeFormatter> SUPPORTED_FORMATTERS = List.of(
            DateTimeFormatter.ISO_LOCAL_DATE,
            DateTimeFormatter.ofPattern("dd/MM/yyyy"),
            DateTimeFormatter.ofPattern("dd-MM-yyyy"),
            DateTimeFormatter.ofPattern("yyyy/MM/dd"),
            DateTimeFormatter.ofPattern("yyyy.MM.dd"),
            DateTimeFormatter.ofPattern("dd.MM.yyyy")
    );

    public static Map<Long, List<EmployeeTimeInProject>> readEmployeesGroupedByProject(InputStream inputStream) {
        Map<Long, List<EmployeeTimeInProject>> employeesPerProject = new HashMap<>();

        try (BufferedReader reader = new BufferedReader(new InputStreamReader(inputStream, StandardCharsets.UTF_8))) {
            String line;
            int lineNumber = 0;

            while ((line = reader.readLine()) != null) {
                lineNumber++;

                if (line.isBlank()) {
                    continue;
                }

                try {
                    String[] parts = line.split(",");

                    if (parts.length != 4) {
                        throw new IllegalArgumentException("Invalid CSV line: " + line);
                    }

                    long employeeId = Long.parseLong(parts[0].trim());
                    long projectId = Long.parseLong(parts[1].trim());
                    LocalDate dateFrom = parseDate(parts[2].trim());
                    LocalDate dateTo = parseDateTo(parts[3].trim());

                    EmployeeTimeInProject currEmployee = new EmployeeTimeInProject(projectId, employeeId, dateFrom, dateTo);

                    employeesPerProject
                            .computeIfAbsent(projectId, id -> new ArrayList<>())
                            .add(currEmployee);
                } catch (DateTimeParseException | IllegalArgumentException e) {
                    throw new IllegalArgumentException("Invalid CSV data at line " + lineNumber + ": " + line, e);
                }
            }
        } catch (IOException e) {
            throw new RuntimeException("Failed to read CSV file", e);
        }

        return employeesPerProject;
    }

    private static LocalDate parseDateTo(String value) {
        if (value.equalsIgnoreCase("NULL")) {
            return LocalDate.now();
        }

        return parseDate(value);
    }

    private static LocalDate parseDate(String value) {
        String trimmedValue = value.trim();

        for (DateTimeFormatter formatter : SUPPORTED_FORMATTERS) {
            try {
                return LocalDate.parse(trimmedValue, formatter);
            } catch (DateTimeParseException ignored) {
                // continue with next iteration
            }
        }

        throw new IllegalArgumentException("Unsupported date format: " + value);
    }
}
