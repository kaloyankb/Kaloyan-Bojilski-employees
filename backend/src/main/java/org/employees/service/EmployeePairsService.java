package org.employees.service;

import org.employees.dto.ProjectDto;
import org.employees.dto.ResponseDTO;
import org.employees.model.CommonDaysForEmployeesInProject;
import org.employees.model.EmployeePair;
import org.employees.model.EmployeeTimeInProject;
import org.employees.utils.DateCompare;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.*;

public class EmployeePairsService {

    public ResponseDTO getBestPairProjects(Map<Long, List<EmployeeTimeInProject>> employeesPerProject) {

        Map<EmployeePair, Integer> overlaps = new HashMap<>();
        Map<EmployeePair, List<CommonDaysForEmployeesInProject>> projectInfoForPairs = new HashMap<>();

        for (Map.Entry<Long, List<EmployeeTimeInProject>> entry: employeesPerProject.entrySet()) {
            List<EmployeeTimeInProject> employeesForCurrProject = entry.getValue();

            for (int i = 0; i < employeesForCurrProject.size(); i++) {
                EmployeeTimeInProject employee1 = employeesForCurrProject.get(i);
                for (int j = i + 1; j < employeesForCurrProject.size(); j++) {
                    EmployeeTimeInProject employee2 = employeesForCurrProject.get(j);

                    int commonDays = calculateOverlap(employee1, employee2);
                    if (commonDays > 0) {
                        CommonDaysForEmployeesInProject commonDaysForEmployees
                                = new CommonDaysForEmployeesInProject(EmployeePair.of(employee1.getEmployeeId(), employee2.getEmployeeId()), entry.getKey(), commonDays);

                        handleOverlaps(commonDaysForEmployees, overlaps, projectInfoForPairs);
                    }
                }
            }
        }

        Map.Entry<EmployeePair, Integer> bestPair = findBestPair(overlaps);
        EmployeePair bestPairIds = bestPair.getKey();
        int bestPairTotalDays = bestPair.getValue();

        List<ProjectDto> projectsForBestPair = projectInfoForPairs.get(bestPairIds)
                .stream().map(this::toProjectDto).toList();

        return new ResponseDTO(bestPairIds.firstEmployeeId(), bestPairIds.secondEmployeeId(), bestPairTotalDays, projectsForBestPair);
    }

    private void handleOverlaps(CommonDaysForEmployeesInProject commonDaysForEmployees,
                                Map<EmployeePair, Integer> overlaps,
                                Map<EmployeePair, List<CommonDaysForEmployeesInProject>> projectInfoForPairs) {

        EmployeePair employeePair = commonDaysForEmployees.employeePair();

        //save current project and days for it for pair
        projectInfoForPairs
                .computeIfAbsent(employeePair, pair -> new ArrayList<>())
                .add(commonDaysForEmployees);

        //update overlapped days for pair
        overlaps.merge(
                employeePair,
                commonDaysForEmployees.commonDays(),
                Integer::sum
        );
    }

    private Map.Entry<EmployeePair, Integer> findBestPair(Map<EmployeePair, Integer> overlaps) {
        return overlaps.entrySet().stream()
                .max(Map.Entry.comparingByValue())
                .orElseThrow(() -> new IllegalStateException("No employee overlaps found"));
    }

    private int calculateOverlap(EmployeeTimeInProject employee1, EmployeeTimeInProject employee2) {
        LocalDate overlapStart = DateCompare.max(employee1.getDateFrom(), employee2.getDateFrom());
        LocalDate overlapEnd = DateCompare.min(employee1.getDateTo(), employee2.getDateTo());

        return (int) ChronoUnit.DAYS.between(overlapStart, overlapEnd) + 1;
    }

    private ProjectDto toProjectDto(CommonDaysForEmployeesInProject commonDaysForEmployeesInProject) {
        return new ProjectDto(
                commonDaysForEmployeesInProject.projectId(),
                commonDaysForEmployeesInProject.commonDays()
        );
    }
}
