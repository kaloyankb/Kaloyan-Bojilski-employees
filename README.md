The employee pairs application The employee pairs application works iwth back end (java 21) and frontend (angular 21.2.12).

Tha application has been tested locally with no container environment.
- Backend: http://localhost:8080/
- Frontend:  http://localhost:4200/ (tested with Google Chrome).

BE exposed endpoint:
http://localhost:8080/employees/pairs

For local connection between different ports a CorsFilter has been exposed on the BE side.


Algorithm:

The solution groups all CSV records by project ID. Then, for each project, it compares every pair of employees assigned to that project and calculates the overlap between their date ranges. Positive overlaps are stored per project and are associated with employee pairs across all projects. After processing all projects, the employee pair with the highest total number of overlapping days across all projects is selected. The API returns that pair, their total number of common days, and the project-level breakdown of their common work.

The configured date formats are:
    "yyyy-MM-dd"
    "dd/MM/yyyy"
    "dd-MM-yyyy"
    "yyyy/MM/dd"
    "yyyy.MM.dd"
    "dd.MM.yyyy"

The app is made scalable and can be modified to visualise any employee pair and their projects breakdown with common working days.