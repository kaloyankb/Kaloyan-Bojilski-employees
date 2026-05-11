package org.employees.controller;

import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import org.employees.dto.ResponseDTO;
import org.employees.model.EmployeeTimeInProject;
import org.employees.service.EmployeePairsService;
import org.employees.utils.CsvReader;

import java.io.InputStream;
import java.util.List;
import java.util.Map;


@Path("/employees")
@Produces(MediaType.APPLICATION_JSON)
public class EmployeePairsController {

    private final EmployeePairsService employeePairsService = new EmployeePairsService();

    @POST
    @Consumes("text/csv")
    @Path("/pairs")
    public Response getSomething(InputStream inputStream) {
        try {
            Map<Long, List<EmployeeTimeInProject>> employeesPerProject =
                    CsvReader.readEmployeesGroupedByProject(inputStream);

            ResponseDTO response = employeePairsService.getBestPairProjects(employeesPerProject);

            return Response.status(Response.Status.OK)
                    .entity(response)
                    .build();
        } catch (IllegalArgumentException e) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity(Map.of("error", e.getMessage()))
                    .build();
        }
    }
}
