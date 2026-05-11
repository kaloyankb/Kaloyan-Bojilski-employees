package org.employees.model;

public record CommonDaysForEmployeesInProject(EmployeePair employeePair, long projectId, int commonDays) {
}
