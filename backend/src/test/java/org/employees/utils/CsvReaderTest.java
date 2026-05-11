package org.employees.utils;

import org.employees.model.EmployeeTimeInProject;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class CsvReaderTest {

    @Test
    void shouldReadEmployeesGroupedByProject() {
        //GIVEN
        String csv = """
                1,100,2020-01-01,2020-01-10
                2,100,2020-01-05,2020-01-15
                3,200,2020-02-01,2020-02-10
                """;

        //WHEN
        Map<Long, List<EmployeeTimeInProject>> result =
                CsvReader.readEmployeesGroupedByProject(toInputStream(csv));

        //THEN
        assertEquals(2, result.size());

        assertTrue(result.containsKey(100L));
        assertTrue(result.containsKey(200L));

        assertEquals(2, result.get(100L).size());
        assertEquals(1, result.get(200L).size());

        EmployeeTimeInProject firstEmployee = result.get(100L).get(0);

        assertEquals(1L, firstEmployee.getEmployeeId());
        assertEquals(100L, firstEmployee.getProjectId());
        assertEquals(LocalDate.of(2020, 1, 1), firstEmployee.getDateFrom());
        assertEquals(LocalDate.of(2020, 1, 10), firstEmployee.getDateTo());
    }

    @Test
    void shouldSupportMultipleDateFormats() {
        //GIVEN
        String csv = """
                1,100,2020-01-01,2020-01-10
                2,100,05/01/2020,15/01/2020
                3,100,06-01-2020,16-01-2020
                """;

        //WHEN
        Map<Long, List<EmployeeTimeInProject>> result =
                CsvReader.readEmployeesGroupedByProject(toInputStream(csv));

        //THEN
        List<EmployeeTimeInProject> employees = result.get(100L);

        assertEquals(3, employees.size());

        assertAll(
                () -> assertEquals(LocalDate.of(2020, 1, 1), employees.get(0).getDateFrom()),
                () -> assertEquals(LocalDate.of(2020, 1, 5), employees.get(1).getDateFrom()),
                () -> assertEquals(LocalDate.of(2020, 1, 6), employees.get(2).getDateFrom())
        );
    }

    @Test
    void shouldParseNullDateToAsToday() {
        //GIVEN
        String csv = """
                1,100,2020-01-01,NULL
                """;

        LocalDate beforeParsing = LocalDate.now();

        //WHEN
        Map<Long, List<EmployeeTimeInProject>> result =
                CsvReader.readEmployeesGroupedByProject(toInputStream(csv));

        LocalDate afterParsing = LocalDate.now();

        LocalDate parsedDateTo = result.get(100L).get(0).getDateTo();

        //THEN
        assertFalse(parsedDateTo.isBefore(beforeParsing));
        assertFalse(parsedDateTo.isAfter(afterParsing));
    }

    @Test
    void shouldThrowExceptionForInvalidColumnCount() {
        //GIVEN
        String csv = """
                1,100,2020-01-01
                """;

        //WHEN
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> CsvReader.readEmployeesGroupedByProject(toInputStream(csv))
        );

        //THEN
        assertTrue(exception.getMessage().contains("Invalid CSV data at line 1"));
    }

    @Test
    void shouldThrowExceptionForInvalidDate() {
        //GIVEN
        String csv = """
                1,100,2020-02-30,2020-03-10
                """;

        //WHEN
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> CsvReader.readEmployeesGroupedByProject(toInputStream(csv))
        );

        //THEN
        assertTrue(exception.getMessage().contains("Invalid CSV data at line 1"));
    }

    private InputStream toInputStream(String csv) {
        return new ByteArrayInputStream(csv.getBytes(StandardCharsets.UTF_8));
    }
}