package tn.fss.cowork.rest.resource;

import com.fasterxml.jackson.core.JsonProcessingException;
import jakarta.persistence.PersistenceException;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;
import tn.fss.cowork.rest.business.ApiException;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * SERVICE LAYER (REST) - Turns every error into the same JSON answer:
 *     {"status": 404, "error": "Member 9 not found"}
 *
 * An ExceptionMapper is called by Jersey when a method throws that kind of exception.
 * @Provider makes Jersey find it automatically.
 */
public final class ErrorMappers {

    private ErrorMappers() {
    }

    /** Builds the JSON error answer. */
    static Response errorResponse(int status, String message) {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("status", status);
        body.put("error", message);
        return Response.status(status).type(MediaType.APPLICATION_JSON).entity(body).build();
    }

    /** Our own business errors (400, 404, 409, 503) -> their status code. */
    @Provider
    public static class BusinessErrors implements ExceptionMapper<ApiException> {
        @Override
        public Response toResponse(ApiException e) {
            return errorResponse(e.status, e.getMessage());
        }
    }

    /** @NotBlank, @Email, @Min... failed -> 400, listing each wrong field. */
    @Provider
    public static class ValidationErrors implements ExceptionMapper<ConstraintViolationException> {
        @Override
        public Response toResponse(ConstraintViolationException e) {
            List<String> problems = new ArrayList<>();
            for (ConstraintViolation<?> violation : e.getConstraintViolations()) {
                // the path looks like "create.arg0.email": keep only the last part, the field name
                String path = violation.getPropertyPath().toString();
                String field = path.substring(path.lastIndexOf('.') + 1);
                problems.add(field + " " + violation.getMessage());
            }
            Collections.sort(problems);
            return errorResponse(400, String.join("; ", problems));
        }
    }

    /** The JSON cannot be read (bad syntax, or "plan": "GOLD" which is not in the enum) -> 400. */
    @Provider
    public static class JsonErrors implements ExceptionMapper<JsonProcessingException> {
        @Override
        public Response toResponse(JsonProcessingException e) {
            return errorResponse(400, "Invalid JSON: " + e.getOriginalMessage());
        }
    }

    /** MySQL refused the change (a UNIQUE / FOREIGN KEY / CHECK constraint) -> 409. */
    @Provider
    public static class DatabaseErrors implements ExceptionMapper<PersistenceException> {
        @Override
        public Response toResponse(PersistenceException e) {
            return errorResponse(409, "Database constraint violated");
        }
    }

    /** Errors made by Jersey itself: unknown URL (404), wrong HTTP verb (405)... */
    @Provider
    public static class HttpErrors implements ExceptionMapper<WebApplicationException> {
        @Override
        public Response toResponse(WebApplicationException e) {
            return errorResponse(e.getResponse().getStatus(), e.getMessage());
        }
    }
}
