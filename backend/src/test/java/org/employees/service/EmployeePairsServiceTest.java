package org.employees.service;

import org.employees.dto.ProjectDto;
import org.employees.dto.ResponseDTO;
import org.employees.model.EmployeeTimeInProject;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class EmployeePairsServiceTest {

    private final EmployeePairsService service = new EmployeePairsService();

    @Test
    void shouldFindBestPairForSingleProject() {
        //GIVEN
        Map<Long, List<EmployeeTimeInProject>> employeesPerProject = Map.of(
                100L, List.of(
                        employee(100L, 1L, "2020-01-01", "2020-01-10"),
                        employee(100L, 2L, "2020-01-05", "2020-01-15"),
                        employee(100L, 3L, "2020-02-01", "2020-02-10")
                )
        );

        //WHEN
        ResponseDTO response = service.getBestPairProjects(employeesPerProject);

        //THEN
        assertEquals(1L, response.employeeId1());
        assertEquals(2L, response.employeeId2());
        assertEquals(6, response.totalDaysWorked());

        assertEquals(1, response.projects().size());

        ProjectDto project = response.projects().get(0);
        assertEquals(100L, project.projectId());
        assertEquals(6, project.daysWorked());
    }

    @Test
    void shouldFindBestPairAcrossMultipleProjects() {
        //GIVEN
        Map<Long, List<EmployeeTimeInProject>> employeesPerProject = Map.of(
                100L, List.of(
                        employee(100L, 1L, "2020-01-01", "2020-01-10"),
                        employee(100L, 2L, "2020-01-05", "2020-01-15")
                ),
                200L, List.of(
                        employee(200L, 1L, "2020-03-01", "2020-03-10"),
                        employee(200L, 2L, "2020-03-05", "2020-03-08")
                ),
                300L, List.of(
                        employee(300L, 3L, "2020-01-01", "2020-01-20"),
                        employee(300L, 4L, "2020-01-10", "2020-01-15")
                )
        );

        //WHEN
        ResponseDTO response = service.getBestPairProjects(employeesPerProject);

        //THEN
        assertEquals(1L, response.employeeId1());
        assertEquals(2L, response.employeeId2());
        assertEquals(10, response.totalDaysWorked());

        assertEquals(2, response.projects().size());

        assertTrue(response.projects().contains(new ProjectDto(100L, 6)));
        assertTrue(response.projects().contains(new ProjectDto(200L, 4)));
    }

    @Test
    void shouldHandleSameDayOverlapAsOneDay() {
        //GIVEN
        Map<Long, List<EmployeeTimeInProject>> employeesPerProject = Map.of(
                100L, List.of(
                        employee(100L, 1L, "2020-01-01", "2020-01-01"),
                        employee(100L, 2L, "2020-01-01", "2020-01-01")
                )
        );

        //WHEN
        ResponseDTO response = service.getBestPairProjects(employeesPerProject);

        //THEN
        assertEquals(1L, response.employeeId1());
        assertEquals(2L, response.employeeId2());
        assertEquals(1, response.totalDaysWorked());

        assertEquals(1, response.projects().size());
        assertEquals(new ProjectDto(100L, 1), response.projects().get(0));
    }

    @Test
    void shouldHandleTouchingDateRangesAsOneDayOverlap() {
        //GIVEN
        Map<Long, List<EmployeeTimeInProject>> employeesPerProject = Map.of(
                100L, List.of(
                        employee(100L, 1L, "2020-01-01", "2020-01-10"),
                        employee(100L, 2L, "2020-01-10", "2020-01-20")
                )
        );

        //WHEN
        ResponseDTO response = service.getBestPairProjects(employeesPerProject);

        //THEN
        assertEquals(1L, response.employeeId1());
        assertEquals(2L, response.employeeId2());
        assertEquals(1, response.totalDaysWorked());

        assertEquals(new ProjectDto(100L, 1), response.projects().get(0));
    }

    @Test
    void shouldThrowExceptionWhenNoOverlapsExist() {
        //GIVEN
        Map<Long, List<EmployeeTimeInProject>> employeesPerProject = Map.of(
                100L, List.of(
                        employee(100L, 1L, "2020-01-01", "2020-01-05"),
                        employee(100L, 2L, "2020-01-06", "2020-01-10")
                )
        );

        //WHEN
        IllegalStateException exception = assertThrows(
                IllegalStateException.class,
                () -> service.getBestPairProjects(employeesPerProject)
        );

        //THEN
        assertEquals("No employee overlaps found", exception.getMessage());
    }

    @Test
    void shouldThrowExceptionWhenInputMapIsEmpty() {
        //GIVEN
        //WHEN
        IllegalStateException exception = assertThrows(
                IllegalStateException.class,
                () -> service.getBestPairProjects(Map.of())
        );

        //THEN
        assertEquals("No employee overlaps found", exception.getMessage());
    }

    private EmployeeTimeInProject employee(long projectId, long employeeId, String dateFrom, String dateTo) {
        return new EmployeeTimeInProject(
                projectId,
                employeeId,
                LocalDate.parse(dateFrom),
                LocalDate.parse(dateTo)
        );
    }
}