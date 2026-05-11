package org.employees.dto;

import java.util.List;

public record ResponseDTO(long employeeId1, long employeeId2, int totalDaysWorked, List<ProjectDto> projects) {
}
