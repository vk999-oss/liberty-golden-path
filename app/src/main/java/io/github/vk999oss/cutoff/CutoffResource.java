package io.github.vk999oss.cutoff;

import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import java.time.Instant;
import java.time.format.DateTimeParseException;
import java.util.Map;

@Path("/cutoff")
@RequestScoped
@Produces(MediaType.APPLICATION_JSON)
public class CutoffResource {

    @Inject
    CutoffSettings settings;

    @GET
    public Response check(@QueryParam("submittedAt") String submittedAt) {
        Instant at;
        try {
            at = submittedAt == null ? Instant.now() : Instant.parse(submittedAt);
        } catch (DateTimeParseException e) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity(Map.of("error", "submittedAt must look like 2026-03-02T15:00:00Z"))
                    .build();
        }
        CutoffCalculator calculator = settings.calculator();
        return Response.ok(Map.of(
                "submittedAt", at.toString(),
                "sameDay", calculator.isSameDay(at),
                "processingDate", calculator.processingDate(at).toString())).build();
    }
}
