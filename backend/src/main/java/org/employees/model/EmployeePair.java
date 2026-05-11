package org.employees.model;

public record EmployeePair(long firstEmployeeId, long secondEmployeeId) {

    public static EmployeePair of(long id1, long id2) {
        long first = Math.min(id1, id2);
        long second = Math.max(id1, id2);

        return new EmployeePair(first, second);
    }
}
