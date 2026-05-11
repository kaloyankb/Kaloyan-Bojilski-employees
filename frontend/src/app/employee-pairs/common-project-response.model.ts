export interface ProjectOverlap {
  projectId: number;
  daysWorked: number;
}

export interface BestEmployeePairResponse {
  employeeId1: number;
  employeeId2: number;
  totalDaysWorked: number;
  projects: ProjectOverlap[];
}