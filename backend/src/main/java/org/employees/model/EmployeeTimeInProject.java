package org.employees.model;

import java.time.LocalDate;

public class EmployeeTimeInProject {

    private final long projectId;
    private final long employeeId;
    private final LocalDate dateFrom;
    private final LocalDate dateTo;

    public EmployeeTimeInProject(long projectId, long employeeId, LocalDate dateFrom, LocalDate dateTo) {
        this.projectId = projectId;
        this.employeeId = employeeId;
        this.dateFrom = dateFrom;
        this.dateTo = dateTo;
    }

    public long getProjectId() {
        return projectId;
    }

    public long getEmployeeId() {
        return employeeId;
    }

    public LocalDate getDateFrom() {
        return dateFrom;
    }

    public LocalDate getDateTo() {
        return dateTo;
    }

    @Override
    public String toString() {
        return "EmployeeTimeInProject{" +
                "projectId=" + projectId +
                ", employeeId=" + employeeId +
                ", dateFrom=" + dateFrom +
                ", dateTo=" + dateTo +
                '}';
    }
}
